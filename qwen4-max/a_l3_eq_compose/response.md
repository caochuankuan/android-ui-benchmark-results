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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/* ---------------- 精确色值（取自设计图） ---------------- */
private val PurplePrimary = Color(0xFF7C3A9D)   // 主紫：选中 chip / 滑杆填充 / 电源键
private val PurpleBadgeBg = Color(0xFFF3D9F0)   // 数值徽章粉底
private val TitleDark = Color(0xFF201430)       // 标题深色
private val TextDark = Color(0xFF2A2135)        // 正文深色
private val LabelGray = Color(0xFF6E6478)       // 频率标签灰
private val TopBarBg = Color(0xFFEDE6F1)        // 顶栏浅紫
private val ScreenBg = Color(0xFFFCFAFD)        // 页面底色
private val CardBg = Color(0xFFF4EEF8)          // 卡片浅紫底
private val PillBg = Color(0xFFE6DBEC)          // POP 标签底
private val TrackGray = Color(0xFFE5DEE9)       // 滑杆轨道 / 圆环灰
private val ChipBorder = Color(0xFFEAE3EE)      // chip 描边
private val DotInactive = Color(0xFFD9D0DE)     // 分页点 / 关闭开关
private val KnobDotDark = Color(0xFF4A4450)     // 0% 圆环端点

/* ---------------- Mock 数据 ---------------- */
private data class Band(val freq: String, val value: Int, val fraction: Float)
private data class Effect(val name: String, val percent: Int, val enabled: Boolean, val accent: Boolean)

private val mockPresets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSICAL")
private val mockBands = listOf(
    Band("31Hz", -1, 0.56f),
    Band("62Hz", +2, 0.65f),
    Band("125Hz", +4, 0.71f),
    Band("250Hz", +5, 0.74f),
    Band("500Hz", +5, 0.74f)
)
private val mockEffects = listOf(
    Effect("Bass Boost", 29, true, true),
    Effect("Virtualizer", 0, false, false),
    Effect("Loudness", 0, false, false)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EqualizerScreen() }
    }
}

/* ---------------- 主页面 ---------------- */
@Composable
fun EqualizerScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .navigationBarsPadding()
    ) {
        TopBar()
        PresetChips()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            EqualizerCard()
            EffectsRow()
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/* ---------------- 顶栏 ---------------- */
@Composable
private fun TopBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TitleDark,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Equalizer",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                WaveformIcon()
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PurplePrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PowerSettingsNew,
                    contentDescription = "Power",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun WaveformIcon() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val heights = listOf(0.35f, 0.6f, 1f, 0.75f, 0.5f, 0.85f, 0.4f)
        val barW = 2.dp.toPx()
        val gap = (size.width - barW * heights.size) / (heights.size - 1)
        heights.forEachIndexed { i, f ->
            val h = size.height * f
            val x = i * (barW + gap)
            drawRoundRect(
                color = TitleDark,
                topLeft = Offset(x, (size.height - h) / 2f),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

/* ---------------- 预设 Chips ---------------- */
@Composable
private fun PresetChips() {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(ScreenBg)
            .padding(vertical = 12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(mockPresets) { name ->
            val selected = name == "POP"
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (selected) PurplePrimary else Color.White)
                    .then(
                        if (selected) Modifier
                        else Modifier.border(1.dp, ChipBorder, RoundedCornerShape(20.dp))
                    )
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    color = if (selected) Color.White else TextDark
                )
            }
        }
    }
}

/* ---------------- 均衡器主卡片 ---------------- */
@Composable
private fun EqualizerCard() {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .padding(top = 4.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(CardBg)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(PillBg)
                .padding(horizontal = 24.dp, vertical = 7.dp)
        ) {
            Text(
                text = "POP",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TitleDark
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            mockBands.forEach { band ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(PurpleBadgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (band.value > 0) "+${band.value}" else "${band.value}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PurplePrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    VerticalSlider(fraction = band.fraction)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = band.freq,
                        fontSize = 11.sp,
                        color = LabelGray
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(PurplePrimary)
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(DotInactive)
            )
        }
    }
}

/* ---------------- 垂直滑杆（Canvas 绘制 + 花形白色旋钮） ---------------- */
@Composable
private fun VerticalSlider(fraction: Float) {
    Canvas(
        modifier = Modifier
            .width(34.dp)
            .height(200.dp)
    ) {
        val w = size.width
        val h = size.height
        val r = w / 2f
        // 灰色轨道
        drawRoundRect(
            color = TrackGray,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(r, r)
        )
        // 紫色填充
        val fillTop = h * (1f - fraction)
        drawRoundRect(
            color = PurplePrimary,
            topLeft = Offset(0f, fillTop),
            size = Size(w, h - fillTop),
            cornerRadius = CornerRadius(r, r)
        )
        // 花形（齿轮状）白色旋钮
        val knobR = 11.dp.toPx()
        val cx = w / 2f
        val cy = fillTop + knobR + 2.dp.toPx()
        val path = Path()
        var first = true
        var deg = 0
        while (deg <= 360) {
            val rad = deg * PI / 180.0
            val rr = knobR * (1f + 0.14f * cos(8f * rad.toFloat()))
            val px = cx + rr * cos(rad).toFloat()
            val py = cy + rr * sin(rad).toFloat()
            if (first) {
                path.moveTo(px, py)
                first = false
            } else {
                path.lineTo(px, py)
            }
            deg += 3
        }
        path.close()
        drawPath(path = path, color = Color.White)
    }
}

/* ---------------- 底部效果卡片行 ---------------- */
@Composable
private fun EffectsRow() {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(mockEffects) { effect ->
            Column(
                modifier = Modifier
                    .width(128.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardBg)
                    .padding(vertical = 20.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProgressRing(percent = effect.percent, accent = effect.accent)
                Spacer(modifier = Modifier.height(16.dp))
                MiniSwitch(on = effect.enabled)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = effect.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextDark
                )
            }
        }
    }
}

/* ---------------- 圆环进度 + 装饰波浪线 ---------------- */
@Composable
private fun ProgressRing(percent: Int, accent: Boolean) {
    Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 3.dp.toPx()
            val inset = stroke / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val startAngle = 120f
            val sweep = 300f
            // 灰色底环（左下留缺口）
            drawArc(
                color = TrackGray,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            // 端点圆点
            val angle = (startAngle + sweep * percent / 100f) * PI.toFloat() / 180f
            val ringR = (size.width - inset * 2) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val dotPos = Offset(
                center.x + ringR * cos(angle),
                center.y + ringR * sin(angle)
            )
            drawCircle(
                color = if (accent) PurplePrimary else KnobDotDark,
                radius = 5.dp.toPx(),
                center = dotPos
            )
            // Bass Boost 左侧紫色波浪装饰线
            if (accent) {
                val wave = Path()
                val x0 = 6.dp.toPx()
                var y = 20.dp.toPx()
                wave.moveTo(x0, y)
                val amp = 4.dp.toPx()
                val step = 11.dp.toPx()
                var dir = 1f
                while (y < 84.dp.toPx()) {
                    val ny = y + step
                    wave.cubicTo(
                        x0 + amp