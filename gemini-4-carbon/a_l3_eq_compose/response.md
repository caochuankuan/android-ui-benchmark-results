```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// ==================== 颜色提取定义 ====================
private val TopBarBgColor = Color(0xFFEEE6EE)
private val TopCircleBtnBg = Color(0xFFFBF8FB)
private val MainBgColor = Color(0xFFFCF9FC)
private val CardBgColor = Color(0xFFF6F1F6)
private val PrimaryPurple = Color(0xFF763F81)
private val InnerBadgeBg = Color(0xFFE7DCE9)
private val ValueCircleBg = Color(0xFFF6DCF8)
private val SliderTrackInactive = Color(0xFFE3DDE4)
private val InactiveDialTrack = Color(0xFFE3DEE4)
private val InactiveThumbDark = Color(0xFF49454E)
private val SwitchOffBg = Color(0xFFE6E0E9)
private val SwitchOffBorder = Color(0xFF79747E)
private val SwitchOffThumb = Color(0xFF79747E)
private val TextPrimary = Color(0xFF1D1B20)
private val TextSecondary = Color(0xFF363238)

// ==================== 数据模型与本地 Mock ====================
data class EqualizerBand(
    val frequency: String,
    val gainDb: Int // 范围: -12 ~ +12
)

data class EffectKnobState(
    val id: String,
    val title: String,
    val percentage: Int, // 0 ~ 100
    val isEnabled: Boolean
)

private val presetList = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSICAL")

private val presetBandsMap = mapOf(
    "FLAT" to listOf(0, 0, 0, 0, 0),
    "ROCK" to listOf(5, 3, -1, 3, 5),
    "POP" to listOf(-1, 2, 4, 5, 5),
    "HIP HOP" to listOf(6, 4, 0, 1, 3),
    "JAZZ" to listOf(3, 2, -2, 2, 4),
    "CLASSICAL" to listOf(4, 3, -1, 2, 4)
)

private val frequenciesPage1 = listOf("31Hz", "62Hz", "125Hz", "250Hz", "500Hz")
private val frequenciesPage2 = listOf("1kHz", "2kHz", "4kHz", "8kHz", "16kHz")

// ==================== 主页面 Composable ====================
@Composable
fun EqualizerScreen() {
    var isPowerOn by remember { mutableStateOf(true) }
    var selectedPreset by remember { mutableStateOf("POP") }
    var currentPage by remember { mutableIntStateOf(0) }

    val bandValues = remember {
        mutableStateListOf(-1, 2, 4, 5, 5)
    }

    val effectsList = remember {
        mutableStateListOf(
            EffectKnobState("bass", "Bass Boost", 29, true),
            EffectKnobState("virtualizer", "Virtualizer", 0, false),
            EffectKnobState("loudness", "Loudness", 0, false)
        )
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MainBgColor)
            .navigationBarsPadding()
    ) {
        // 顶部状态栏安全区 + Header
        TopHeaderBar(
            isPowerOn = isPowerOn,
            onPowerToggle = { isPowerOn = !isPowerOn },
            onBackClick = {}
        )

        // 主体可滚动内容区域
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            // 1. 预设横向滚动标签栏 (FLAT, ROCK, POP, HIP HOP, JAZZ...)
            PresetChipsRow(
                presets = presetList,
                selectedPreset = selectedPreset,
                onSelectPreset = { preset ->
                    selectedPreset = preset
                    val targetGains = presetBandsMap[preset] ?: listOf(0, 0, 0, 0, 0)
                    for (i in targetGains.indices) {
                        bandValues[i] = targetGains[i]
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2. 中间均衡器频段卡片
            EqualizerMainCard(
                presetName = selectedPreset,
                frequencies = if (currentPage == 0) frequenciesPage1 else frequenciesPage2,
                gains = bandValues,
                currentPage = currentPage,
                onPageChange = { currentPage = it },
                onGainChange = { index, newGain ->
                    bandValues[index] = newGain.coerceIn(-12, 12)
                },
                modifier = Modifier.padding(horizontal = 18.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. 底部音效旋钮横向卡片列表 (Bass Boost, Virtualizer, Loudness...)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(effectsList) { index, effect ->
                    EffectControlCard(
                        state = effect,
                        onToggleChange = { enabled ->
                            val newPct = if (enabled && effect.percentage == 0) 29 else if (!enabled) 0 else effect.percentage
                            effectsList[index] = effect.copy(isEnabled = enabled, percentage = newPct)
                        },
                        onPercentageChange = { pct ->
                            effectsList[index] = effect.copy(
                                percentage = pct,
                                isEnabled = pct > 0
                            )
                        }
                    )
                }
            }
        }
    }
}

// ==================== 顶部导航栏 ====================
@Composable
private fun TopHeaderBar(
    isPowerOn: Boolean,
    onPowerToggle: () -> Unit,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBgColor)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 返回圆形按钮
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(TopCircleBtnBg)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // 标题 Equalizer
        Text(
            text = "Equalizer",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            letterSpacing = (-0.2).sp,
            modifier = Modifier.weight(1f)
        )

        // 右侧波形图标按钮
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(TopCircleBtnBg)
                .clickable {},
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = "Visualizer",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // 右侧电源开关按钮
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isPowerOn) PrimaryPurple else SwitchOffThumb)
                .clickable(onClick = onPowerToggle),
            contentAlignment = Alignment.Center
        ) {
            PowerSymbolCanvas(
                color = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun PowerSymbolCanvas(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.0.dp.toPx()
        val radius = size.minDimension / 2f - strokeWidth / 2f
        // 顶部留空的圆弧
        drawArc(
            color = color,
            startAngle = -58f,
            sweepAngle = 296f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius + 1.dp.toPx()),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        // 顶部竖线
        drawLine(
            color = color,
            start = Offset(center.x, 0.5.dp.toPx()),
            end = Offset(center.x, center.y),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

// ==================== 预设标签横向滚动栏 ====================
@Composable
private fun PresetChipsRow(
    presets: List<String>,
    selectedPreset: String,
    onSelectPreset: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(presets) { _, preset ->
            val isSelected = preset == selectedPreset
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) PrimaryPurple else Color.White)
                    .clickable { onSelectPreset(preset) }
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset,
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else TextPrimary,
                    letterSpacing = 0.3.sp
                )
            }
        }
    }
}

// ==================== 中间五段均衡器主卡片 ====================
@Composable
private fun EqualizerMainCard(
    presetName: String,
    frequencies: List<String>,
    gains: List<Int>,
    currentPage: Int,
    onPageChange: (Int) -> Unit,
    onGainChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(CardBgColor)
            .padding(top = 20.dp, bottom = 16.dp, start = 18.dp, end = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 顶部小胶囊标签 "POP"
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(InnerBadgeBg)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = presetName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF141216),
                letterSpacing = 0.4.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 五列均衡器滑块
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            frequencies.forEachIndexed { index, freq ->
                val gain = gains.getOrElse(index) { 0 }
                VerticalEqBandSlider(
                    frequency = freq,
                    gainDb = gain,
                    onGainChange = { newGain -> onGainChange(index, newGain) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 底部分页圆点指示器
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(2) { pageIdx ->
                val active = pageIdx == currentPage
                Box(
                    modifier = Modifier
                        .size(8.5.dp)
                        .clip(CircleShape)
                        .background(if (active) PrimaryPurple else Color(0xFFE5DFEA))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onPageChange(pageIdx) }
                )
            }
        }
    }
}

// ==================== 单列均衡器滑块组件 ====================
@Composable
private fun VerticalEqBandSlider(
    frequency: String,
    gainDb: Int,
    onGainChange: (Int) -> Unit
) {
    val formattedGain = when {
        gainDb > 0 -> "+$gainDb"
        else -> "$gainDb"
    }

    // 根据原图精确映射滑块填充高度比例:
    // -1 -> ~0.55, +2 -> ~0.64, +4 -> ~0.70, +5 -> ~0.73
    // 范围映射 [-15..+14] 以保持原图完全一致的视觉比例，且支持手势上下拖动调节
    val minRange = -15f
    val maxRange = 14f
    val normalizedFill = ((gainDb - minRange) / (maxRange - minRange)).coerceIn(0.22f, 1.0f)

    var trackHeightPx by remember { mutableStateOf(1f) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(52.dp)
    ) {
        // 顶部粉紫色圆形增益数值徽章
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(ValueCircleBg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = formattedGain,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 粗胶囊垂直轨道 + 紫色填充条 + 白色八角齿轮星形滑块点
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(216.dp)
                .clip(CircleShape)
                .background(SliderTrackInactive)
                .onSizeChanged { trackHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val yRatio = 1f - (change.position.y / trackHeightPx).coerceIn(0f, 1f)
                        val mappedDb = (minRange + yRatio * (maxRange - minRange))
                            .roundToInt()
                            .coerceIn(-12, 12)
                        onGainChange(mappedDb)
                    }
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            // 底部向上的紫色圆角胶囊填充条
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(normalizedFill)
                    .clip(CircleShape)
                    .background(PrimaryPurple),
                contentAlignment = Alignment.TopCenter
            ) {
                // 顶部内嵌白色八角柔和星形徽章 (Material 3 8-point Scallop/Cookie Shape)
                ScallopStarThumb(
                    color = Color.White,
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 底部频率文字
        Text(
            text = frequency,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary,
            maxLines = 1
        )
    }
}

// 绘制滑块顶部的8瓣圆润花朵/八角星图标
@Composable
private fun ScallopStarThumb(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension / 2f
        val innerR = outerR * 0.78f
        val points = 8
        val path = Path()
        val totalVertices = points * 2

        val vertices = List(totalVertices) { i ->
            val angle = (i * PI / points) - PI / 2.0
            val r = if (i % 2 == 0) outerR else innerR
            Offset(
                x = cx + (r * cos(angle)).toFloat(),
                y = cy + (r * sin(angle)).toFloat()
            )
        }

        // 用二次贝塞尔曲线平滑所有顶点，还原圆润波浪星形
        val firstMid = Offset(
            (vertices.last().x + vertices.first().x) / 2f,
            (vertices.last().y + vertices.first().y) / 2f
        )
        path.moveTo(firstMid.x, firstMid.y)

        for (i in vertices.indices) {
            val current = vertices[i]
            val next = vertices[(i + 1) % vertices.size]
            val mid = Offset((current.x + next.x) / 2f, (current.y + next.y) / 2f)
            path.quadraticTo(current.x, current.y, mid.x, mid.y)
        }
        path.close()

        drawPath(path = path, color = color)
    }
}

// ==================== 底部音效旋钮卡片 (Bass Boost / Virtualizer / Loudness) ====================
@Composable
private fun EffectControlCard(
    state: EffectKnobState,
    onToggleChange: (Boolean) -> Unit,
    onPercentageChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .width(142.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CardBgColor)
            .padding(top = 16.dp, bottom = 18.dp, start = 12.dp, end = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 顶部波浪弧形旋钮 + 中心百分比
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center
        ) {
            WavyCircularDial(
                percentage = state.percentage,
                isEnabled = state.isEnabled,
                onValueChange = onPercentageChange,
                modifier = Modifier.fillMaxSize()
            )

            Text(
                text = "${state.percentage}%",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Material 3 风格定制开关
        CustomM3Switch(
            checked = state.isEnabled,
            onCheckedChange = onToggleChange
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 音效名称
        Text(
            text = state.title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ==================== 自定义波浪圆弧刻度盘 (还原 Bass Boost 波浪弧线与 0% 圆点间隙) ====================
@Composable
private fun WavyCircularDial(
    percentage: Int,
    isEnabled: Boolean,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var boxSize by remember { mutableStateOf(Size.Zero) }

    // 刻度盘起始角与总扫过角 (左下 135° 顺时针 270° 至右下 45°)
    val startAngleDeg = 135f
    val totalSweepDeg = 270f

    Canvas(
        modifier = modifier
            .onSizeChanged { boxSize = Size(it.width.toFloat(), it.height.toFloat()) }
            .pointerInput(isEnabled) {
                detectDragGestures { change, _ ->
                    change.consume()
                    if (boxSize.width > 0f) {
                        val dx = change.position.x - boxSize.width / 2f
                        val dy = change.position.y - boxSize.height / 2f
                        var deg = (atan2(dy, dx) * 180f / PI.toFloat())
                        if (deg < 0f) deg += 360f
                        // 将角度转换到相对于 135° 起点
                        var rel = deg - startAngleDeg
                        if (rel < 0f) rel += 360f
                        if (rel <= totalSweepDeg + 30f) {
                            val clamped = rel.coerceIn(0f, totalSweepDeg)
                            val newPct = ((clamped / totalSweepDeg) * 100f).roundToInt()
                            onValueChange(newPct)
                        }
                    }
                }
            }
    ) {
        val strokeWidth = 3.5.dp.toPx()
        val waveAmplitude = 2.8.dp.toPx()
        val thumbRadius = 7.5.dp.toPx()
        val radius = (size.minDimension / 2f) - thumbRadius - 3.dp.toPx()
        val centerOffset = Offset(size.width / 2f, size.height / 2f)

        val progress = (percentage / 100f).coerceIn(0f, 1f)
        val currentAngleDeg = startAngleDeg + progress * totalSweepDeg

        if (!isEnabled || percentage == 0) {
            // 未激活 / 0% 状态：左下角深灰实心圆点，灰色圆弧从略上方留出呼吸间隙后开始绘制
            val gapDeg = 16f
            val inactiveArcStart = startAngleDeg + gapDeg
            val inactiveArcSweep = totalSweepDeg - gapDeg

            drawArc(
                color = InactiveDialTrack,
                startAngle = inactiveArcStart,
                sweepAngle = inactiveArcSweep,
                useCenter = false,
                topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // 起点 135° 处的深灰色圆点滑块
            val startRad = startAngleDeg * (PI.toFloat() / 180f)
            val thumbPos = Offset(
                x = centerOffset.x + radius * cos(startRad),
                y = centerOffset.y + radius * sin(startRad)
            )
            drawCircle(
                color = InactiveThumbDark,
                radius = thumbRadius,
                center = thumbPos
            )
        } else {
            // 激活状态 (如 Bass Boost 29%)：
            // 1. 先绘制从当前角度到终点的浅灰色剩余平滑圆弧
            val remainingSweep = (totalSweepDeg - progress * totalSweepDeg).coerceAtLeast(0f)
            if (remainingSweep > 2f) {
                drawArc(
                    color = InactiveDialTrack,
                    startAngle = currentAngleDeg,
                    sweepAngle = remainingSweep,
                    useCenter = false,
                    topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            // 2. 绘制从 135° 到当前角度的紫色正弦波浪轨迹 (还原 Material 3 Expressive 波浪进度条)
            val activeSweep = progress * totalSweepDeg
            val wavePath = Path()
            val steps = (activeSweep * 2.2f).roundToInt().coerceAtLeast(24)
            // 每约 21 度一个完整正弦波周期，在 29% (~78°) 时正好呈现约 3.5 个优美波峰波谷
            val waveAngularFreq = (2f * PI.toFloat()) / 21f

            for (i in 0..steps) {
                val t = i.toFloat() / steps.toFloat()
                val deg = startAngleDeg + t * activeSweep
                val rad = deg * (PI.toFloat() / 180f)
                // 两端略微收敛振幅，使末端衔接圆点更自然，同时保留起点明显的波浪弯钩感
                val endTaper = if (t > 0.88f) ((1f - t) / 0.12f) else 1f
                val deltaDeg = deg - startAngleDeg
                val rWave = radius + waveAmplitude * sin(deltaDeg * waveAngularFreq + 0.8f) * endTaper

                val px = centerOffset.x + rWave * cos(rad)
                val py = centerOffset.y + rWave * sin(rad)
                if (i == 0) {
                    wavePath.moveTo(px, py)
                } else {
                    wavePath.lineTo(px, py)
                }
            }

            drawPath(
                path = wavePath,
                color = PrimaryPurple,
                style = Stroke(
                    width = 3.8.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // 3. 当前进度处的紫色圆形滑块
            val thumbRad = currentAngleDeg * (PI.toFloat() / 180f)
            val thumbCenter = Offset(
                x = centerOffset.x + radius * cos(thumbRad),
                y = centerOffset.y + radius * sin(thumbRad)
            )
            drawCircle(
                color = PrimaryPurple,
                radius = thumbRadius,
                center = thumbCenter
            )
        }
    }
}

// ==================== 定制 Material 3 胶囊开关组件 ====================
@Composable
private fun CustomM3Switch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    if (checked) {
        // 开启状态：紫色背景，右侧大白色圆球
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(25.dp)
                .clip(CircleShape)
                .background(PrimaryPurple)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) { onCheckedChange(false) }
                .padding(horizontal = 3.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Box(
                modifier = Modifier
                    .size(19.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    } else {
        // 关闭状态：浅灰紫底色 + 细灰描边，左侧深灰较小圆点
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(25.dp)
                .clip(CircleShape)
                .background(SwitchOffBg)
                .border(width = 1.3.dp, color = SwitchOffBorder, shape = CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) { onCheckedChange(true) }
                .padding(horizontal = 5.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(SwitchOffThumb)
            )
        }
    }
}

// ==================== Android Studio 预览 ====================
@Preview(showBackground = true, showSystemUi = true, device = "spec:width=412dp,height=892dp,dpi=420")
@Composable
fun EqualizerScreenPreview() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MainBgColor
    ) {
        EqualizerScreen()
    }
}
```

### 关键还原细节简述：
1. **Material 3 Expressive 细节绘制**：底部音效卡片（如 `Bass Boost` 29%）使用 `Canvas` 极坐标正弦函数精准绘制了紫色波浪圆弧进度条，并与右侧未激活圆弧平滑衔接；在 `0%` 关闭态（`Virtualizer` / `Loudness`）下还原了左下角深色圆点与灰色圆弧起点之间的呼吸留白间隙。
2. **自定义五段均衡器胶囊滑块**：精确还原了粉紫色圆形 dB 徽章（`#F6DCF8`）、粗圆角轨道（`#E3DDE4`）、深紫色填充柱（`#763F81`），并通过二次贝塞尔曲线路径（`ScallopStarThumb`）绘制出填充柱顶部内嵌的白色 8 瓣圆润花星图标，同时支持上下拖拽手势实时调节增益。
3. **色彩层次与布局边缘**：严格提取原图的粉紫灰微色调体系（顶栏 `#EEE6EE`、页面背景 `#FCF9FC`、大圆角卡片 `#F6F1F6`），同时为预设栏（右侧自然截断露出 `JAZZ`）与底部音效卡片栏（右侧露出 `Loudness`）配置了 `LazyRow` 横向滚动容器与状态栏/导航栏安全区内边距。