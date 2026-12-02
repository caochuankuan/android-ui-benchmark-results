## 设计思路

1. **视觉基调**：采用「深空墨蓝 + 琥珀暖金」的深色科技配色，深色底衬托出发光的卡片与柔和的径向光晕，既符合夜间家居场景，又凸显设备状态。
2. **信息层级**：顶部标题 → 环境概览大卡（温度主视觉 + 三项指标）→ 场景胶囊栏 → 双列设备卡 → 底部悬浮总控栏，自上而下逐级递进，20dp 统一水平留白与 24dp 卡片圆角形成节奏感。
3. **状态联动**：用单一 `RoomState` 数据类承载全部设备状态，场景切换通过 `applyTo()` 拷贝整份快照，实现「选场景 → 灯/空调/窗帘/净化器自动调整」的真实联动。
4. **微交互质感**：自绘 `GlowSwitch` 弹簧滑块、场景选中缩放 + 填色过渡、卡片边框随开关状态渐变色、温度数字轻量字重与 `animateColorAsState` 统一 250~300ms 时长，让每次点击都有明确反馈。
5. **工程化拆分**：`AppColors` 常量、`RoomState` Mock 模型、`DeviceCardBase` 通用卡基座与四个独立设备卡 Composable 各司其职，单文件可直接编译运行。

```kotlin
package com.example.smartliving

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/* =========================================================================================
 *  配色规范
 * ======================================================================================= */
object AppColors {
    val BgTop = Color(0xFF0A0E13)
    val BgBottom = Color(0xFF111823)
    val Surface = Color(0xFF161E29)
    val SurfaceHigh = Color(0xFF1F2A38)
    val Stroke = Color(0xFF2A3546)
    val Accent = Color(0xFFFFC46B)
    val AccentDeep = Color(0xFFFF9A3C)
    val Mint = Color(0xFF6FE3C4)
    val TextPrimary = Color(0xFFF3F6FA)
    val TextSecondary = Color(0xFF97A5B7)
    val TextMuted = Color(0xFF5E6B7D)
    val Off = Color(0xFF303C4B)
}

/* =========================================================================================
 *  Mock 数据模型
 * ======================================================================================= */
enum class SceneMode(val title: String, val emoji: String) {
    HOME("回家", "🏠"),
    MOVIE("观影", "🎬"),
    GUEST("会客", "👥"),
    SLEEP("睡眠", "🌙")
}

enum class CurtainState(val label: String) {
    OPEN("开"),
    CLOSED("合"),
    PAUSED("暂停")
}

data class RoomState(
    val scene: SceneMode = SceneMode.HOME,
    val lightOn: Boolean = true,
    val brightness: Float = 0.85f,
    val acOn: Boolean = true,
    val acTemp: Int = 26,
    val curtain: CurtainState = CurtainState.OPEN,
    val purifierOn: Boolean = true,
    val purifierLevel: Int = 2
)

private fun SceneMode.applyTo(current: RoomState): RoomState = when (this) {
    SceneMode.HOME -> current.copy(
        scene = SceneMode.HOME,
        lightOn = true,
        brightness = 0.85f,
        acOn = true,
        acTemp = 26,
        curtain = CurtainState.OPEN,
        purifierOn = true,
        purifierLevel = 2
    )

    SceneMode.MOVIE -> current.copy(
        scene = SceneMode.MOVIE,
        lightOn = true,
        brightness = 0.18f,
        acOn = true,
        acTemp = 25,
        curtain = CurtainState.CLOSED,
        purifierOn = true,
        purifierLevel = 1
    )

    SceneMode.GUEST -> current.copy(
        scene = SceneMode.GUEST,
        lightOn = true,
        brightness = 1f,
        acOn = true,
        acTemp = 24,
        curtain = CurtainState.OPEN,
        purifierOn = true,
        purifierLevel = 3
    )

    SceneMode.SLEEP -> current.copy(
        scene = SceneMode.SLEEP,
        lightOn = false,
        brightness = 0.10f,
        acOn = true,
        acTemp = 27,
        curtain = CurtainState.CLOSED,
        purifierOn = false,
        purifierLevel = 1
    )
}

private fun RoomState.toggleAll(): RoomState {
    val allOn = lightOn && acOn && purifierOn && curtain == CurtainState.OPEN
    val target = !allOn
    return copy(
        lightOn = target,
        acOn = target,
        purifierOn = target,
        curtain = if (target) CurtainState.OPEN else CurtainState.CLOSED
    )
}

private val purifierLevelNames = listOf("低", "中", "高")

/* =========================================================================================
 *  主页面
 * ======================================================================================= */
@Composable
fun LivingRoomScreen(modifier: Modifier = Modifier) {
    var state by remember { mutableStateOf(RoomState()) }
    val allOn = state.lightOn && state.acOn && state.purifierOn && state.curtain == CurtainState.OPEN

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AppColors.BgTop, AppColors.BgBottom)))
    ) {
        // 背景氛围光晕
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 80.dp, y = (-120).dp)
                .size(300.dp)
                .background(
                    Brush.radialGradient(
                        listOf(AppColors.Accent.copy(alpha = 0.20f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-110).dp, y = 140.dp)
                .size(280.dp)
                .background(
                    Brush.radialGradient(
                        listOf(AppColors.Mint.copy(alpha = 0.12f), Color.Transparent)
                    ),
                    CircleShape
                )
        )

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp)
                .padding(bottom = 124.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            HeaderRow()

            Spacer(Modifier.height(18.dp))
            EnvironmentCard()

            Spacer(Modifier.height(24.dp))
            SectionHeader(title = "场景模式", hint = "一键切换居家氛围")
            Spacer(Modifier.height(12.dp))
            SceneRow(
                selected = state.scene,
                onSelect = { picked -> state = picked.applyTo(state) }
            )

            Spacer(Modifier.height(24.dp))
            SectionHeader(title = "设备控制", hint = "6 台设备在线")
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LightCard(
                    on = state.lightOn,
                    brightness = state.brightness,
                    onToggle = { state = state.copy(lightOn = it) },
                    onBrightness = { state = state.copy(brightness = it) },
                    modifier = Modifier
                        .weight(1f)
                        .height(212.dp)
                )
                AcCard(
                    on = state.acOn,
                    temp = state.acTemp,
                    onToggle = { state = state.copy(acOn = it) },
                    onTempChange = { state = state.copy(acTemp = it) },
                    modifier = Modifier
                        .weight(1f)
                        .height(212.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CurtainCard(
                    state = state.curtain,
                    onSelect = { state = state.copy(curtain = it) },
                    modifier = Modifier
                        .weight(1f)
                        .height(212.dp)
                )
                PurifierCard(
                    on = state.purifierOn,
                    level = state.purifierLevel,
                    onToggle = { state = state.copy(purifierOn = it) },
                    onLevel = { state = state.copy(purifierLevel = it) },
                    modifier = Modifier
                        .weight(1f)
                        .height(212.dp)
                )
            }
        }

        MasterSwitchBar(
            allOn = allOn,
            onToggleAll = { state = state.toggleAll() },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

/* =========================================================================================
 *  顶部标题
 * ======================================================================================= */
@Composable
private fun HeaderRow() {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "我的客厅",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary,
                letterSpacing = 0.4.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "全屋智能 · 已连接",
                fontSize = 12.sp,
                color = AppColors.TextSecondary
            )
        }
        Box(
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            AppColors.Accent.copy(alpha = 0.28f),
                            AppColors.Mint.copy(alpha = 0.18f)
                        )
                    )
                )
                .border(1.dp, AppColors.Stroke, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "A",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.TextPrimary
            )
        }
    }
}

/* =========================================================================================
 *  环境概览卡
 * ======================================================================================= */
@Composable
private fun EnvironmentCard() {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1E2A3B), Color(0xFF141B25))
                )
            )
            .border(1.dp, AppColors.Stroke, RoundedCornerShape(28.dp))
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 60.dp, y = (-60).dp)
                .size(200.dp)
                .background(
                    Brush.radialGradient(
                        listOf(AppColors.Accent.copy(alpha = 0.26f), Color.Transparent)
                    ),
                    CircleShape
                )
        )

        Column(Modifier.padding(20.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "环境概览",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.weight(1f))
                StatusPill(text = "体感舒适", color = AppColors.Mint)
            }

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "24",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Light,
                    color = AppColors.TextPrimary
                )
                Text(
                    text = "°C",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.Accent,
                    modifier = Modifier.padding(bottom = 12.dp, start = 2.dp)
                )
            }
            Text(
                text = "客厅实时室温",
                fontSize = 11.sp,
                color = AppColors.TextMuted
            )

            Spacer(Modifier.height(18.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricItem(label = "相对湿度", value = "52%", modifier = Modifier.weight(1f))
                Box(
                    Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(AppColors.Stroke)
                )
                MetricItem(label = "PM2.5", value = "优", modifier = Modifier.weight(1f))
                Box(
                    Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(AppColors.Stroke)
                )
                MetricItem(label = "在线设备", value = "6 台", modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, fontSize = 11.sp, color = AppColors.TextMuted)
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary
        )
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

/* =========================================================================================
 *  分区标题
 * ======================================================================================= */
@Composable
private fun SectionHeader(title: String, hint: String) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = hint,
            fontSize = 11.sp,
            color = AppColors.TextMuted
        )
    }
}

/* =========================================================================================
 *  场景切换栏
 * ======================================================================================= */
@Composable
private fun SceneRow(selected: SceneMode, onSelect: (SceneMode) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SceneMode.values().forEach { scene ->
            val isSelected = scene == selected
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1f else 0.955f,
                animationSpec = tween(220),
                label = "sceneScale"
            )
            val bg by animateColorAsState(
                targetValue = if (isSelected) AppColors.Accent else AppColors.Surface,
                animationSpec = tween(250),
                label = "sceneBg"
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) Color(0xFF1B1206) else AppColors.TextSecondary,
                animationSpec = tween(250),
                label = "sceneFg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) Color.Transparent else AppColors.Stroke,
                animationSpec = tween(250),
                label = "sceneBorder"
            )

            Column(
                Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(20.dp))
                    .background(bg)
                    .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                    .clickable { onSelect(scene) }
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = scene.emoji, fontSize = 18.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = scene.title,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = fg
                )
            }
        }
    }
}

/* =========================================================================================
 *  设备卡通用基座
 * ======================================================================================= */
@Composable
private fun DeviceCardBase(
    title: String,
    subtitle: String,
    icon: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (active) AppColors.SurfaceHigh else AppColors.Surface,
        animationSpec = tween(300),
        label = "cardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) AppColors.Accent.copy(alpha = 0.45f) else AppColors.Stroke,
        animationSpec = tween(300),
        label = "cardBorder"
    )
    val iconBg by animateColorAsState(
        targetValue = if (active) AppColors.Accent.copy(alpha = 0.18f) else AppColors.Off.copy(alpha = 0.5f),
        animationSpec = tween(300),
        label = "cardIconBg"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 17.sp)
            }
            Spacer(Modifier.weight(1f))
            trailing()
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = subtitle,
            fontSize = 11.sp,
            color = AppColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.weight(1f))

        content()
    }
}

/* =========================================================================================
 *  自绘弹簧开关
 * ======================================================================================= */
@Composable
private fun GlowSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) AppColors.Accent else AppColors.Off,
        animationSpec = tween(250),
        label = "switchTrack"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) Color(0xFF201505) else AppColors.TextSecondary,
        animationSpec = tween(250),
        label = "switchThumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "switchThumbOffset"
    )

    Box(
        Modifier
            .size(width = 48.dp, height = 28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable { onCheckedChange(!checked) }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                Modifier
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        }
    }
}

/* =========================================================================================
 *  主灯卡片
 * ======================================================================================= */
@Composable
private fun LightCard(
    on: Boolean,
    brightness: Float,
    onToggle: (Boolean) -> Unit,
    onBrightness: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val percent = (brightness * 100).roundToInt()
    DeviceCardBase(
        modifier = modifier,
        title = "主灯",
        subtitle = if (on) "客厅主照明" else "已关闭",
        icon = "💡",
        active = on,
        trailing = { GlowSwitch(checked = on, onCheckedChange = onToggle) }
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "亮度调节", fontSize = 11.sp, color = AppColors.TextMuted)
            Text(
                text = "$percent%",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (on) AppColors.Accent else AppColors.TextMuted
            )
        }
        Spacer(Modifier.height(4.dp))
        Slider(
            value = brightness,
            onValueChange = onBrightness,
            valueRange = 0.05f..1f,
            enabled = on,
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp),
            colors = SliderDefaults.colors(
                thumbColor = AppColors.Accent,
                activeTrackColor = AppColors.Accent,
                inactiveTrackColor = AppColors.Off,
                disabledThumbColor = AppColors.TextMuted,
                disabledActiveTrackColor = AppColors.Off,
                disabledInactiveTrackColor = AppColors.Off.copy(alpha = 0.5f)
            )
        )
    }
}

/* =========================================================================================
 *  空调卡片
 * ======================================================================================= */
@Composable
private fun AcCard(
    on: Boolean,
    temp: Int,
    onToggle: (Boolean) -> Unit,
    onTempChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    DeviceCardBase(
        modifier = modifier,
        title = "空调",
        subtitle = if (on) "制冷 · 自动风" else "已关闭",
        icon = "❄️",
        active = on,
        trailing = { GlowSwitch(checked = on, onCheckedChange = onToggle) }
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepButton(
                text = "−",
                enabled = on && temp > 16,
                onClick = { onTempChange(temp - 1) }
            )
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$temp",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Light,
                    color = if (on) AppColors.TextPrimary else AppColors.TextMuted
                )
                Text(
                    text = "°C",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (on) AppColors.Accent else AppColors.TextMuted,
                    modifier = Modifier.padding(bottom = 5.dp, start = 1.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            StepButton(
                text = "+",
                enabled = on && temp < 30,
                onClick = { onTempChange(temp + 1) }
            )
        }
    }
}

@Composable
private fun StepButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(
        targetValue = if (enabled) AppColors.Off else AppColors.Off.copy(alpha = 0.4f),
        animationSpec = tween(220),
        label = "stepBg"
    )
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) AppColors.TextPrimary else AppColors.TextMuted
        )
    }
}

/* =========================================================================================
 *  电动窗帘卡片
 * ======================================================================================= */
@Composable
private fun CurtainCard(
    state: CurtainState,
    onSelect: (CurtainState) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = state != CurtainState.CLOSED
    val subtitle = when (state) {
        CurtainState.OPEN -> "已完全打开"
        CurtainState.CLOSED -> "已完全闭合"
        CurtainState.PAUSED -> "已暂停在半开"
    }
    DeviceCardBase(
        modifier = modifier,
        title = "电动窗帘",
        subtitle = subtitle,
        icon = "🪟",
        active = active,
        trailing = {
            Box(
                Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(
                        if (active) AppColors.Accent.copy(alpha = 0.16f)
                        else AppColors.Off.copy(alpha = 0.6f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (active) "开" else "合",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (active) AppColors.Accent else AppColors.TextMuted
                )
            }
        }
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AppColors.Off.copy(alpha = 0.45f))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            CurtainState.values().forEach { item ->
                val isSel = item == state
                val segBg by animateColorAsState(
                    targetValue = if (isSel) AppColors.Accent else Color.Transparent,
                    animationSpec = tween(220),
                    label = "segBg"
                )
                val segFg by animateColorAsState(
                    targetValue = if (isSel) Color(0xFF1B1206) else AppColors.TextSecondary,
                    animationSpec = tween(220),
                    label = "segFg"
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(30.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(segBg)
                        .clickable { onSelect(item) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
                        color = segFg
                    )
                }
            }
        }
    }
}

/* =========================================================================================
 *  空气净化器卡片
 * ======================================================================================= */
@Composable
private fun PurifierCard(
    on: Boolean,
    level: Int,
    onToggle: (Boolean) -> Unit,
    onLevel: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val levelName = purifierLevelNames.getOrElse(level - 1) { "中" }
    DeviceCardBase(
        modifier = modifier,
        title = "空气净化器",
        subtitle = if (on) "PM2.5 优 · $levelName 档" else "已关闭",
        icon = "🌬️",
        active = on,
        trailing = { GlowSwitch(checked = on, onCheckedChange = onToggle) }
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            purifierLevelNames.forEachIndexed { index, label ->
                val itemLevel = index + 1
                val isSel = on && itemLevel == level
                val segBg by animateColorAsState(
                    targetValue = if (isSel) AppColors.Mint.copy(alpha = 0.22f) else Color.Transparent,
                    animationSpec = tween(220),
                    label = "levelBg"
                )
                val segFg by animateColorAsState(
                    targetValue = when {
                        isSel -> AppColors.Mint
                        on -> AppColors.TextSecondary
                        else -> AppColors.TextMuted.copy(alpha = 0.6f)
                    },
                    animationSpec = tween(220),
                    label = "levelFg"
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            if (isSel) segBg else AppColors.Off.copy(alpha = 0.45f)
                        )
                        .clickable(enabled = on) { onLevel(itemLevel) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
                        color = segFg
                    )
                }
            }
        }
    }
}

/* =========================================================================================
 *  底部一键总控栏
 * ======================================================================================= */
@Composable
private fun MasterSwitchBar(
    allOn: Boolean,
    onToggleAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (allOn) AppColors.Accent.copy(alpha = 0.4f) else AppColors.Stroke,
        animationSpec = tween(300),
        label = "masterBorder"
    )
    Row(
        modifier
            .navigationBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF1F2937), Color(0xFF161E29))
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(26.dp))
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = if (allOn) "全屋设备运行中" else "一键开启全屋",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.TextPrimary
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = if (allOn) "点击关闭全部设备" else "让客厅回到舒适状态",
                fontSize = 11.sp,
                color = AppColors.TextSecondary
            )
        }
        GlowSwitch(checked = allOn, onCheckedChange = { onToggleAll() })
    }
}

/* =========================================================================================
 *  Activity
 * ======================================================================================= */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = AppColors.BgTop,
                    surface = AppColors.Surface,
                    primary = AppColors.Accent,
                    onPrimary = Color(0xFF1B1206),
                    onBackground = AppColors.TextPrimary,
                    onSurface = AppColors.TextPrimary
                )
            ) {
                LivingRoomScreen()
            }
        }
    }
}

/* =========================================================================================
 *  Preview
 * ======================================================================================= */
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LivingRoomScreenPreview() {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = AppColors.BgTop,
            surface = AppColors.Surface,
            primary = AppColors.Accent,
            onPrimary = Color(0xFF1B1206),
            onBackground = AppColors.TextPrimary,
            onSurface = AppColors.TextPrimary
        )
    ) {
        LivingRoomScreen()
    }
}
```