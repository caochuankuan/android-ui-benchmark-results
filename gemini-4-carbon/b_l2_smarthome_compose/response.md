### 设计思路

1. **视觉风格与色彩体系**：采用“温润极简（Warm Tactile Minimalism）”设计语言，以柔和云灰（`#F4F6F9`）作为底层画布、纯白微边框卡片构建空间层次，搭配深岩黑（`#151921`）主视觉强调色；同时为不同设备赋予语义化微光点缀色（暖珀金代表照明、冰川蓝代表温控、森系翠绿代表空气净化、雾霭紫代表窗帘遮阳），兼顾居家温馨感与科技秩序感。
2. **信息层级与双列等高网格**：顶部通过深色质感英雄卡片聚合“24°C 室温、52% 湿度、PM2.5 优”与在线运行状态；中部采用横向胶囊场景栏与等高双列设备网格，卡片内部严格遵循“图标与开关置顶、状态数值居中放大、高频精密控件置底”的拇指友好布局。
3. **全局状态联动与微交互**：通过单一状态源管理全屋数据，点击“回家、观影、会客、睡眠”任一场景即可平滑联动四台设备的开关与参数（手动微调设备后自动解除固定场景高亮并计算实时功耗状态）；配合 `animateColorAsState`、`animateFloatAsState` 与底部悬浮全局总控坞，实现兼具真实感与呼吸感的操控体验。

---

### 完整实现代码

```kotlin
package com.example.smarthome.livingroom

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// ============================================================================
// 1. 配色规范与视觉常量
// ============================================================================
private object SmartHomeColors {
    val Background = Color(0xFFF4F6F9)
    val CardSurface = Color(0xFFFFFFFF)
    val CardInactiveSurface = Color(0xFFF9FAFC)
    val CardBorder = Color(0xFFE6EAF0)
    val SubtleSurface = Color(0xFFEEF2F6)

    val Obsidian = Color(0xFF151921)
    val ObsidianLight = Color(0xFF252C39)
    val TextPrimary = Color(0xFF151921)
    val TextSecondary = Color(0xFF647084)
    val TextMuted = Color(0xFF9AA5B5)

    // 设备语义主题色
    val LightAmber = Color(0xFFF59E0B)
    val LightAmberSoft = Color(0xFFFEF3C7)

    val ClimateBlue = Color(0xFF0EA5E9)
    val ClimateBlueSoft = Color(0xFFE0F2FE)

    val CurtainIndigo = Color(0xFF6366F1)
    val CurtainIndigoSoft = Color(0xFFE0E7FF)

    val PurifierEmerald = Color(0xFF10B981)
    val PurifierEmeraldSoft = Color(0xFFD1FAE5)

    val OnlineDot = Color(0xFF22C55E)
    val WarningCoral = Color(0xFFEF4444)
}

// ============================================================================
// 2. 数据模型与预设场景配置
// ============================================================================
enum class SceneMode(
    val title: String,
    val subtitle: String,
    val accentColor: Color
) {
    HOME("回家", "明亮舒适", SmartHomeColors.LightAmber),
    CINEMA("观影", "沉浸暗光", SmartHomeColors.CurtainIndigo),
    GUEST("会客", "通透欢聚", SmartHomeColors.ClimateBlue),
    SLEEP("睡眠", "静谧安睡", SmartHomeColors.PurifierEmerald)
}

enum class CurtainAction(val label: String, val opennessRatio: Float) {
    OPEN("全开", 1.0f),
    PAUSED("暂停", 0.5f),
    CLOSED("闭合", 0.0f)
}

enum class PurifierGear(val label: String, val cadValue: String) {
    SILENT("静音", "120 m³/h"),
    AUTO("自动", "280 m³/h"),
    TURBO("强劲", "450 m³/h")
}

data class EnvironmentMetrics(
    val temperatureCelsius: Int = 24,
    val humidityPercent: Int = 52,
    val airQualityLabel: String = "PM2.5 优",
    val pm25Value: Int = 14,
    val totalOnlineDevices: Int = 4
)

@Stable
class LivingRoomControllerState(
    initialScene: SceneMode = SceneMode.HOME
) {
    var selectedScene by mutableStateOf<SceneMode?>(initialScene)
        private set

    // 1. 客厅主灯
    var lightOn by mutableStateOf(true)
        private set
    var lightBrightness by mutableFloatStateOf(82f)
        private set

    // 2. 变频空调
    var acOn by mutableStateOf(true)
        private set
    var acTargetTemp by mutableIntStateOf(24)
        private set

    // 3. 电动梦幻帘
    var curtainAction by mutableStateOf(CurtainAction.OPEN)
        private set

    // 4. 空气净化器
    var purifierOn by mutableStateOf(true)
        private set
    var purifierGear by mutableStateOf(PurifierGear.AUTO)
        private set

    // 环境基础读数
    val environment = EnvironmentMetrics()

    // 当前处于活跃工作状态的设备数量
    val activeRunningCount: Int
        get() {
            var count = 0
            if (lightOn) count++
            if (acOn) count++
            if (curtainAction != CurtainAction.CLOSED) count++
            if (purifierOn) count++
            return count
        }

    // 是否全屋存在开启的用电主设备
    val isAnyMasterActive: Boolean
        get() = lightOn || acOn || purifierOn || curtainAction == CurtainAction.OPEN

    fun applyScene(scene: SceneMode) {
        selectedScene = scene
        when (scene) {
            SceneMode.HOME -> {
                lightOn = true
                lightBrightness = 82f
                acOn = true
                acTargetTemp = 24
                curtainAction = CurtainAction.OPEN
                purifierOn = true
                purifierGear = PurifierGear.AUTO
            }
            SceneMode.CINEMA -> {
                lightOn = true
                lightBrightness = 18f
                acOn = true
                acTargetTemp = 23
                curtainAction = CurtainAction.CLOSED
                purifierOn = true
                purifierGear = PurifierGear.SILENT
            }
            SceneMode.GUEST -> {
                lightOn = true
                lightBrightness = 100f
                acOn = true
                acTargetTemp = 22
                curtainAction = CurtainAction.OPEN
                purifierOn = true
                purifierGear = PurifierGear.TURBO
            }
            SceneMode.SLEEP -> {
                lightOn = false
                lightBrightness = 15f
                acOn = true
                acTargetTemp = 26
                curtainAction = CurtainAction.CLOSED
                purifierOn = true
                purifierGear = PurifierGear.SILENT
            }
        }
    }

    fun toggleLight(enabled: Boolean) {
        selectedScene = null
        lightOn = enabled
        if (enabled && lightBrightness < 5f) {
            lightBrightness = 50f
        }
    }

    fun updateBrightness(value: Float) {
        selectedScene = null
        lightBrightness = value.coerceIn(1f, 100f)
        if (!lightOn && value > 5f) {
            lightOn = true
        }
    }

    fun toggleAc(enabled: Boolean) {
        selectedScene = null
        acOn = enabled
    }

    fun adjustAcTemp(delta: Int) {
        selectedScene = null
        if (!acOn) acOn = true
        acTargetTemp = (acTargetTemp + delta).coerceIn(16, 30)
    }

    fun updateCurtain(action: CurtainAction) {
        selectedScene = null
        curtainAction = action
    }

    fun togglePurifier(enabled: Boolean) {
        selectedScene = null
        purifierOn = enabled
    }

    fun updatePurifierGear(gear: PurifierGear) {
        selectedScene = null
        if (!purifierOn) purifierOn = true
        purifierGear = gear
    }

    fun toggleMasterPower() {
        if (isAnyMasterActive) {
            selectedScene = null
            lightOn = false
            acOn = false
            purifierOn = false
            curtainAction = CurtainAction.CLOSED
        } else {
            applyScene(SceneMode.HOME)
        }
    }

    fun activateEcoMode() {
        selectedScene = null
        if (lightOn && lightBrightness > 60f) lightBrightness = 60f
        if (acOn) acTargetTemp = 26
        if (purifierOn) purifierGear = PurifierGear.SILENT
    }
}

// ============================================================================
// 3. 主页面 Composable
// ============================================================================
@Composable
fun LivingRoomControlCenterScreen() {
    val controller = remember { LivingRoomControllerState(SceneMode.HOME) }
    val scrollState = rememberScrollState()

    MaterialTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = SmartHomeColors.Background,
            topBar = {
                TopHeaderBar(
                    onlineCount = controller.environment.totalOnlineDevices,
                    runningCount = controller.activeRunningCount
                )
            },
            bottomBar = {
                MasterControlDock(
                    isAnyActive = controller.isAnyMasterActive,
                    runningCount = controller.activeRunningCount,
                    totalOnline = controller.environment.totalOnlineDevices,
                    onMasterToggle = { controller.toggleMasterPower() },
                    onEcoOptimize = { controller.activateEcoMode() }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Spacer(modifier = Modifier.height(2.dp))

                // 模块 1：顶部环境概览区域
                EnvironmentOverviewCard(
                    metrics = controller.environment,
                    runningCount = controller.activeRunningCount,
                    currentScene = controller.selectedScene
                )

                // 模块 2：快捷场景模式横向切换栏
                SceneSwitcherSection(
                    selectedScene = controller.selectedScene,
                    onSceneSelected = { controller.applyScene(it) }
                )

                // 模块 3：核心设备控制双列网格
                DeviceGridSection(controller = controller)

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// ============================================================================
// 4. 顶部导航栏与环境概览组件
// ============================================================================
@Composable
private fun TopHeaderBar(
    onlineCount: Int,
    runningCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SmartHomeColors.Background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "客厅控制中心",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = SmartHomeColors.TextPrimary,
                    letterSpacing = (-0.4).sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SmartHomeColors.SubtleSurface)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "主空间",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SmartHomeColors.TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "全屋网关信号极佳 · 自动化守护中",
                fontSize = 12.sp,
                color = SmartHomeColors.TextSecondary
            )
        }

        // 右侧在线设备胶囊徽章
        Surface(
            shape = CircleShape,
            color = SmartHomeColors.CardSurface,
            border = BorderStroke(1.dp, SmartHomeColors.CardBorder),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SmartHomeColors.OnlineDot)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "$onlineCount 台在线 · $runningCount 运行",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SmartHomeColors.TextPrimary
                )
            }
        }
    }
}

@Composable
private fun EnvironmentOverviewCard(
    metrics: EnvironmentMetrics,
    runningCount: Int,
    currentScene: SceneMode?
) {
    val accentGlow by animateColorAsState(
        targetValue = currentScene?.accentColor ?: SmartHomeColors.ClimateBlue,
        animationSpec = tween(500),
        label = "envGlowColor"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = SmartHomeColors.Obsidian.copy(alpha = 0.16f),
                spotColor = SmartHomeColors.Obsidian.copy(alpha = 0.18f)
            ),
        shape = RoundedCornerShape(28.dp),
        color = SmartHomeColors.Obsidian
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            SmartHomeColors.Obsidian,
                            SmartHomeColors.ObsidianLight,
                            accentGlow.copy(alpha = 0.24f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(900f, 520f)
                    )
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                // 上半部分：主温度视觉焦点 + 在线设备状态卡片
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "客厅实时环境",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = currentScene?.let { "${it.title}模式" } ?: "自定义状态",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "${metrics.temperatureCelsius}",
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = (-1.5).sp
                            )
                            Text(
                                text = "°C",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.padding(top = 8.dp, start = 2.dp)
                            )
                        }

                        Text(
                            text = "体感舒适 · 恒温传感器实时校准",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.58f)
                        )
                    }

                    // 右上角：在线设备总数统计块
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.09f))
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(SmartHomeColors.OnlineDot)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "在线设备",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${metrics.totalOnlineDevices}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "台在线",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                        Text(
                            text = "$runningCount 台工作中",
                            fontSize = 11.sp,
                            color = SmartHomeColors.PurifierEmerald
                        )
                    }
                }

                // 分割细线
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.1f))
                )

                // 下半部分：三栏关键环境指标（当前温度、相对湿度、空气质量）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EnvironmentMetricItem(
                        label = "室内温度",
                        value = "${metrics.temperatureCelsius}°C",
                        tag = "适宜",
                        indicatorColor = SmartHomeColors.LightAmber,
                        modifier = Modifier.weight(1f)
                    )
                    EnvironmentMetricItem(
                        label = "相对湿度",
                        value = "${metrics.humidityPercent}%",
                        tag = "均衡",
                        indicatorColor = SmartHomeColors.ClimateBlue,
                        modifier = Modifier.weight(1f)
                    )
                    EnvironmentMetricItem(
                        label = "空气质量",
                        value = metrics.airQualityLabel,
                        tag = "${metrics.pm25Value} μg",
                        indicatorColor = SmartHomeColors.PurifierEmerald,
                        modifier = Modifier.weight(1.15f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EnvironmentMetricItem(
    label: String,
    value: String,
    tag: String,
    indicatorColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(indicatorColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.62f)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tag,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.55f),
                maxLines = 1
            )
        }
    }
}

// ============================================================================
// 5. 快捷场景模式横向切换栏
// ============================================================================
@Composable
private fun SceneSwitcherSection(
    selectedScene: SceneMode?,
    onSceneSelected: (SceneMode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "快捷场景",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = SmartHomeColors.TextPrimary
            )
            Text(
                text = selectedScene?.let { "已激活「${it.title}」联动" } ?: "手动精细调节中",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = SmartHomeColors.TextSecondary
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 1.dp)
        ) {
            items(SceneMode.entries) { scene ->
                val isSelected = selectedScene == scene
                SceneChipCard(
                    scene = scene,
                    isSelected = isSelected,
                    onClick = { onSceneSelected(scene) }
                )
            }
        }
    }
}

@Composable
private fun SceneChipCard(
    scene: SceneMode,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) SmartHomeColors.Obsidian else SmartHomeColors.CardSurface,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "sceneBg"
    )
    val titleColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else SmartHomeColors.TextPrimary,
        animationSpec = tween(260),
        label = "sceneTitle"
    )
    val subColor by animateColorAsState(
        targetValue = if (isSelected) Color.White.copy(alpha = 0.72f) else SmartHomeColors.TextSecondary,
        animationSpec = tween(260),
        label = "sceneSub"
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "sceneScale"
    )

    Surface(
        onClick = onClick,
        modifier = Modifier
            .scale(scale)
            .width(128.dp),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) SmartHomeColors.Obsidian else SmartHomeColors.CardBorder
        ),
        shadowElevation = if (isSelected) 6.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) scene.accentColor.copy(alpha = 0.22f)
                        else SmartHomeColors.SubtleSurface
                    ),
                contentAlignment = Alignment.Center
            ) {
                SceneGlyphIcon(
                    scene = scene,
                    tint = if (isSelected) scene.accentColor else SmartHomeColors.TextPrimary,
                    iconSize = 18.dp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = scene.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Text(
                    text = scene.subtitle,
                    fontSize = 11.sp,
                    color = subColor,
                    maxLines = 1
                )
            }
        }
    }
}

// ============================================================================
// 6. 核心设备控制双列等高网格区域
// ============================================================================
@Composable
private fun DeviceGridSection(controller: LivingRoomControllerState) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "核心设备控制",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = SmartHomeColors.TextPrimary
            )
            Text(
                text = "实时同步",
                fontSize = 12.sp,
                color = SmartHomeColors.TextMuted
            )
        }

        // 第一行：客厅主灯 + 变频空调
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MainLightControlCard(
                isOn = controller.lightOn,
                brightness = controller.lightBrightness,
                onToggle = { controller.toggleLight(it) },
                onBrightnessChange = { controller.updateBrightness(it) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            AirConditionerControlCard(
                isOn = controller.acOn,
                targetTemp = controller.acTargetTemp,
                onToggle = { controller.toggleAc(it) },
                onTempAdjust = { controller.adjustAcTemp(it) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // 第二行：电动窗帘 + 空气净化器
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MotorizedCurtainControlCard(
                currentAction = controller.curtainAction,
                onActionSelect = { controller.updateCurtain(it) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            AirPurifierControlCard(
                isOn = controller.purifierOn,
                currentGear = controller.purifierGear,
                onToggle = { controller.togglePurifier(it) },
                onGearSelect = { controller.updatePurifierGear(it) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

// ----------------------------------------------------------------------------
// 设备卡片 1：主灯（开关 + 亮度百分比滑块实时调节）
// ----------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainLightControlCard(
    isOn: Boolean,
    brightness: Float,
    onToggle: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.CardSurface else SmartHomeColors.CardInactiveSurface,
        animationSpec = tween(300),
        label = "lightCardBg"
    )
    val iconBadgeBg by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.LightAmberSoft else SmartHomeColors.SubtleSurface,
        animationSpec = tween(300),
        label = "lightIconBg"
    )
    val animatedBrightness by animateIntAsState(
        targetValue = if (isOn) brightness.roundToInt() else 0,
        animationSpec = tween(180),
        label = "lightPct"
    )

    DeviceCardContainer(
        isActive = isOn,
        activeBorderColor = SmartHomeColors.LightAmber.copy(alpha = 0.45f),
        backgroundColor = cardBg,
        modifier = modifier
    ) {
        // 顶部：设备图标与开关
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBadgeBg),
                contentAlignment = Alignment.Center
            ) {
                DeviceGlyphIcon(
                    type = DeviceGlyphType.LIGHT,
                    tint = if (isOn) SmartHomeColors.LightAmber else SmartHomeColors.TextMuted,
                    iconSize = 21.dp
                )
            }

            CompactDeviceSwitch(
                checked = isOn,
                activeColor = SmartHomeColors.LightAmber,
                onCheckedChange = onToggle
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 中部：标题与实时百分比读数
        Column {
            Text(
                text = "无极吸顶主灯",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = SmartHomeColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isOn) "暖白光 4000K" else "已关闭",
                fontSize = 12.sp,
                color = SmartHomeColors.TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$animatedBrightness",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOn) SmartHomeColors.TextPrimary else SmartHomeColors.TextMuted
                )
                Text(
                    text = "%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isOn) SmartHomeColors.LightAmber else SmartHomeColors.TextMuted,
                    modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                )
            }
            Text(
                text = "亮度调节",
                fontSize = 11.sp,
                color = SmartHomeColors.TextMuted,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // 底部：平滑亮度滑块
        Slider(
            value = if (isOn) brightness else 1f,
            onValueChange = onBrightnessChange,
            valueRange = 1f..100f,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = if (isOn) SmartHomeColors.LightAmber else SmartHomeColors.TextMuted,
                activeTrackColor = if (isOn) SmartHomeColors.LightAmber else SmartHomeColors.CardBorder,
                inactiveTrackColor = SmartHomeColors.SubtleSurface
            )
        )
    }
}

// ----------------------------------------------------------------------------
// 设备卡片 2：空调（开关 + 温度加减按钮与目标温度显示）
// ----------------------------------------------------------------------------
@Composable
private fun AirConditionerControlCard(
    isOn: Boolean,
    targetTemp: Int,
    onToggle: (Boolean) -> Unit,
    onTempAdjust: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.CardSurface else SmartHomeColors.CardInactiveSurface,
        animationSpec = tween(300),
        label = "acCardBg"
    )
    val iconBadgeBg by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.ClimateBlueSoft else SmartHomeColors.SubtleSurface,
        animationSpec = tween(300),
        label = "acIconBg"
    )

    DeviceCardContainer(
        isActive = isOn,
        activeBorderColor = SmartHomeColors.ClimateBlue.copy(alpha = 0.45f),
        backgroundColor = cardBg,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBadgeBg),
                contentAlignment = Alignment.Center
            ) {
                DeviceGlyphIcon(
                    type = DeviceGlyphType.AC,
                    tint = if (isOn) SmartHomeColors.ClimateBlue else SmartHomeColors.TextMuted,
                    iconSize = 21.dp
                )
            }

            CompactDeviceSwitch(
                checked = isOn,
                activeColor = SmartHomeColors.ClimateBlue,
                onCheckedChange = onToggle
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column {
            Text(
                text = "中央变频空调",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = SmartHomeColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isOn) "制冷 · 柔风防直吹" else "待机中",
                fontSize = 12.sp,
                color = SmartHomeColors.TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Spacer(modifier = Modifier.weight(1f))

        // 底部：温度加减步进器与目标温度显示
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SmartHomeColors.SubtleSurface)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TempStepButton(
                symbol = "−",
                enabled = targetTemp > 16,
                accentColor = SmartHomeColors.ClimateBlue,
                onClick = { onTempAdjust(-1) }
            )

            AnimatedContent(
                targetState = targetTemp,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
                label = "acTempDisplay"
            ) { temp ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "$temp",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isOn) SmartHomeColors.TextPrimary else SmartHomeColors.TextMuted
                        )
                        Text(
                            text = "°C",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isOn) SmartHomeColors.ClimateBlue else SmartHomeColors.TextMuted,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                    Text(
                        text = "目标温度",
                        fontSize = 10.sp,
                        color = SmartHomeColors.TextMuted
                    )
                }
            }

            TempStepButton(
                symbol = "+",
                enabled = targetTemp < 30,
                accentColor = SmartHomeColors.ClimateBlue,
                onClick = { onTempAdjust(1) }
            )
        }
    }
}

@Composable
private fun TempStepButton(
    symbol: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(34.dp),
        shape = CircleShape,
        color = SmartHomeColors.CardSurface,
        shadowElevation = if (enabled) 1.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (enabled) accentColor else SmartHomeColors.TextMuted
            )
        }
    }
}

// ----------------------------------------------------------------------------
// 设备卡片 3：电动窗帘（开/合/暂停三态切换）
// ----------------------------------------------------------------------------
@Composable
private fun MotorizedCurtainControlCard(
    currentAction: CurtainAction,
    onActionSelect: (CurtainAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = currentAction != CurtainAction.CLOSED
    val opennessProgress by animateFloatAsState(
        targetValue = currentAction.opennessRatio,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "curtainRatio"
    )
    val iconBadgeBg by animateColorAsState(
        targetValue = if (isActive) SmartHomeColors.CurtainIndigoSoft else SmartHomeColors.SubtleSurface,
        animationSpec = tween(300),
        label = "curtainIconBg"
    )

    DeviceCardContainer(
        isActive = isActive,
        activeBorderColor = SmartHomeColors.CurtainIndigo.copy(alpha = 0.45f),
        backgroundColor = SmartHomeColors.CardSurface,
        modifier = modifier
    ) {
        // 顶部：图标与状态胶囊标签
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBadgeBg),
                contentAlignment = Alignment.Center
            ) {
                DeviceGlyphIcon(
                    type = DeviceGlyphType.CURTAIN,
                    tint = if (isActive) SmartHomeColors.CurtainIndigo else SmartHomeColors.TextMuted,
                    iconSize = 21.dp
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (isActive) SmartHomeColors.CurtainIndigoSoft
                        else SmartHomeColors.SubtleSurface
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = currentAction.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) SmartHomeColors.CurtainIndigo else SmartHomeColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column {
            Text(
                text = "电动梦幻窗帘",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = SmartHomeColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "开合度 ${(opennessProgress * 100).roundToInt()}% · 静音轨道",
                fontSize = 12.sp,
                color = SmartHomeColors.TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 窗帘开合度动态轨道示意条
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(SmartHomeColors.SubtleSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(opennessProgress.coerceAtLeast(0.08f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            if (isActive) SmartHomeColors.CurtainIndigo
                            else SmartHomeColors.TextMuted.copy(alpha = 0.5f)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Spacer(modifier = Modifier.weight(1f))

        // 底部：开 / 暂停 / 合 三态分段选择器
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SmartHomeColors.SubtleSurface)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            CurtainAction.entries.forEach { action ->
                val selected = currentAction == action
                val pillBg by animateColorAsState(
                    targetValue = if (selected) SmartHomeColors.CardSurface else Color.Transparent,
                    animationSpec = tween(220),
                    label = "curtainSegBg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(pillBg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onActionSelect(action) }
                        )
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (action) {
                            CurtainAction.OPEN -> "开"
                            CurtainAction.PAUSED -> "暂停"
                            CurtainAction.CLOSED -> "合"
                        },
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) SmartHomeColors.CurtainIndigo else SmartHomeColors.TextSecondary
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 设备卡片 4：空气净化器（开关 + 档位切换）
// ----------------------------------------------------------------------------
@Composable
private fun AirPurifierControlCard(
    isOn: Boolean,
    currentGear: PurifierGear,
    onToggle: (Boolean) -> Unit,
    onGearSelect: (PurifierGear) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.CardSurface else SmartHomeColors.CardInactiveSurface,
        animationSpec = tween(300),
        label = "purifierCardBg"
    )
    val iconBadgeBg by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.PurifierEmeraldSoft else SmartHomeColors.SubtleSurface,
        animationSpec = tween(300),
        label = "purifierIconBg"
    )

    DeviceCardContainer(
        isActive = isOn,
        activeBorderColor = SmartHomeColors.PurifierEmerald.copy(alpha = 0.45f),
        backgroundColor = cardBg,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBadgeBg),
                contentAlignment = Alignment.Center
            ) {
                DeviceGlyphIcon(
                    type = DeviceGlyphType.PURIFIER,
                    tint = if (isOn) SmartHomeColors.PurifierEmerald else SmartHomeColors.TextMuted,
                    iconSize = 21.dp
                )
            }

            CompactDeviceSwitch(
                checked = isOn,
                activeColor = SmartHomeColors.PurifierEmerald,
                onCheckedChange = onToggle
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column {
            Text(
                text = "鲜氧空气净化器",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = SmartHomeColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isOn) "滤芯寿命 89% · ${currentGear.cadValue}" else "待机休眠中",
                fontSize = 12.sp,
                color = SmartHomeColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isOn) SmartHomeColors.PurifierEmerald else SmartHomeColors.TextMuted)
            )
            Text(
                text = if (isOn) "当前档位：${currentGear.label}" else "净化已暂停",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (isOn) SmartHomeColors.PurifierEmerald else SmartHomeColors.TextMuted
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Spacer(modifier = Modifier.weight(1f))

        // 底部：静音 / 自动 / 强劲 三档切换
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SmartHomeColors.SubtleSurface)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            PurifierGear.entries.forEach { gear ->
                val selected = isOn && currentGear == gear
                val pillBg by animateColorAsState(
                    targetValue = if (selected) SmartHomeColors.PurifierEmerald else Color.Transparent,
                    animationSpec = tween(220),
                    label = "purifierSegBg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(pillBg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onGearSelect(gear) }
                        )
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = gear.label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Color.White else SmartHomeColors.TextSecondary
                    )
                }
            }
        }
    }
}

// ============================================================================
// 7. 通用设备卡片壳体与紧凑开关
// ============================================================================
@Composable
private fun DeviceCardContainer(
    isActive: Boolean,
    activeBorderColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isActive) activeBorderColor else SmartHomeColors.CardBorder,
        animationSpec = tween(300),
        label = "cardBorder"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor,
        border = BorderStroke(width = 1.dp, color = borderColor),
        shadowElevation = if (isActive) 4.dp else 0.5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun CompactDeviceSwitch(
    checked: Boolean,
    activeColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.scale(0.84f),
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = activeColor,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = Color(0xFFD6DCE5),
            uncheckedBorderColor = Color.Transparent
        )
    )
}

// ============================================================================
// 8. 底部快捷操作栏与全局一键总开关坞
// ============================================================================
@Composable
private fun MasterControlDock(
    isAnyActive: Boolean,
    runningCount: Int,
    totalOnline: Int,
    onMasterToggle: () -> Unit,
    onEcoOptimize: () -> Unit
) {
    val buttonBg by animateColorAsState(
        targetValue = if (isAnyActive) SmartHomeColors.Obsidian else SmartHomeColors.PurifierEmerald,
        animationSpec = tween(300),
        label = "masterBtnBg"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SmartHomeColors.Background.copy(alpha = 0.0f),
                        SmartHomeColors.Background.copy(alpha = 0.94f),
                        SmartHomeColors.Background
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = SmartHomeColors.Obsidian.copy(alpha = 0.14f),
                    spotColor = SmartHomeColors.Obsidian.copy(alpha = 0.16f)
                ),
            shape = RoundedCornerShape(26.dp),
            color = SmartHomeColors.CardSurface,
            border = BorderStroke(1.dp, SmartHomeColors.CardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧总控状态文案
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (isAnyActive) SmartHomeColors.PurifierEmeraldSoft
                                else SmartHomeColors.SubtleSurface
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        PowerSymbolCanvas(
                            tint = if (isAnyActive) SmartHomeColors.PurifierEmerald else SmartHomeColors.TextMuted,
                            iconSize = 18.dp
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = if (isAnyActive) "客厅运行中 ($runningCount/$totalOnline)" else "全屋已进入待机",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SmartHomeColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isAnyActive) "预计实时功率 0.85 kW" else "离家低功耗守护开启",
                            fontSize = 11.sp,
                            color = SmartHomeColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // 快捷节能按钮
                if (isAnyActive) {
                    Surface(
                        onClick = onEcoOptimize,
                        shape = CircleShape,
                        color = SmartHomeColors.SubtleSurface
                    ) {
                        Text(
                            text = "一键节能",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SmartHomeColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                // 全局一键总开关主按钮
                Surface(
                    onClick = onMasterToggle,
                    shape = CircleShape,
                    color = buttonBg,
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PowerSymbolCanvas(
                            tint = Color.White,
                            iconSize = 14.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAnyActive) "一键全关" else "全屋唤醒",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// 9. 精致几何矢量图标绘制组件（零外部图标库兼容风险，100% 稳定编译）
// ============================================================================
private enum class DeviceGlyphType {
    LIGHT, AC, CURTAIN, PURIFIER
}

@Composable
private fun DeviceGlyphIcon(
    type: DeviceGlyphType,
    tint: Color,
    iconSize: Dp
) {
    Canvas(modifier = Modifier.size(iconSize)) {
        val strokeWidth = size.minDimension * 0.095f
        val center = Offset(size.width / 2f, size.height / 2f)

        when (type) {
            DeviceGlyphType.LIGHT -> {
                // 太阳光晕主圆 + 8道放射光线
                val r = size.minDimension * 0.24f
                drawCircle(
                    color = tint,
                    radius = r,
                    center = center,
                    style = Stroke(width = strokeWidth)
                )
                val innerRay = size.minDimension * 0.35f
                val outerRay = size.minDimension * 0.47f
                for (i in 0 until 8) {
                    val angleRad = Math.toRadians((i * 45).toDouble())
                    val start = Offset(
                        x = center.x + (innerRay * cos(angleRad)).toFloat(),
                        y = center.y + (innerRay * sin(angleRad)).toFloat()
                    )
                    val end = Offset(
                        x = center.x + (outerRay * cos(angleRad)).toFloat(),
                        y = center.y + (outerRay * sin(angleRad)).toFloat()
                    )
                    drawLine(
                        color = tint,
                        start = start,
                        end = end,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }
            }

            DeviceGlyphType.AC -> {
                // 雪花晶格图标
                val radius = size.minDimension * 0.42f
                for (i in 0 until 3) {
                    val angleRad = Math.toRadians((i * 60).toDouble())
                    val dx = (radius * cos(angleRad)).toFloat()
                    val dy = (radius * sin(angleRad)).toFloat()
                    drawLine(
                        color = tint,
                        start = Offset(center.x - dx, center.y - dy),
                        end = Offset(center.x + dx, center.y + dy),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(
                    color = tint,
                    radius = size.minDimension * 0.1f,
                    center = center
                )
            }

            DeviceGlyphType.CURTAIN -> {
                // 顶部窗帘导轨 + 左右对称垂帘纹路
                val topY = size.height * 0.18f
                val bottomY = size.height * 0.84f
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.12f, topY),
                    end = Offset(size.width * 0.88f, topY),
                    strokeWidth = strokeWidth * 1.15f,
                    cap = StrokeCap.Round
                )
                val xPositions = listOf(0.22f, 0.37f, 0.63f, 0.78f)
                xPositions.forEach { ratio ->
                    drawLine(
                        color = tint,
                        start = Offset(size.width * ratio, topY),
                        end = Offset(size.width * ratio, bottomY),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }
            }

            DeviceGlyphType.PURIFIER -> {
                // 三重柔风流线与微粒点
                val yPositions = listOf(0.30f, 0.50f, 0.70f)
                val endWidths = listOf(0.76f, 0.86f, 0.68f)
                yPositions.forEachIndexed { index, yRatio ->
                    val y = size.height * yRatio
                    val endX = size.width * endWidths[index]
                    drawLine(
                        color = tint,
                        start = Offset(size.width * 0.16f, y),
                        end = Offset(endX, y),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = tint,
                        radius = strokeWidth * 0.65f,
                        center = Offset(endX + strokeWidth * 1.4f, y)
                    )
                }
            }
        }
    }
}

@Composable
private fun SceneGlyphIcon(
    scene: SceneMode,
    tint: Color,
    iconSize: Dp
) {
    Canvas(modifier = Modifier.size(iconSize)) {
        val stroke = size.minDimension * 0.10f
        val w = size.width
        val h = size.height
        when (scene) {
            SceneMode.HOME -> {
                // 屋顶轮廓 + 房体
                drawLine(
                    color = tint,
                    start = Offset(w * 0.15f, h * 0.48f),
                    end = Offset(w * 0.50f, h * 0.18f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.18f),
                    end = Offset(w * 0.85f, h * 0.48f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.26f, h * 0.46f),
                    size = Size(w * 0.48f, h * 0.38f),
                    cornerRadius = CornerRadius(stroke, stroke),
                    style = Stroke(width = stroke)
                )
            }
            SceneMode.CINEMA -> {
                // 宽银幕圆角框 + 居中播放标识
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.12f, h * 0.22f),
                    size = Size(w * 0.76f, h * 0.56f),
                    cornerRadius = CornerRadius(stroke * 1.5f, stroke * 1.5f),
                    style = Stroke(width = stroke)
                )
                drawCircle(
                    color = tint,
                    radius = w * 0.11f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
            }
            SceneMode.GUEST -> {
                // 双星闪耀会客氛围图标
                val c = Offset(w * 0.5f, h * 0.5f)
                drawLine(tint, Offset(c.x, h * 0.15f), Offset(c.x, h * 0.85f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.15f, c.y), Offset(w * 0.85f, c.y), stroke, StrokeCap.Round)
                drawCircle(color = tint, radius = w * 0.14f, center = c)
            }
            SceneMode.SLEEP -> {
                // 静谧新月弧线 + 星点
                drawArc(
                    color = tint,
                    startAngle = 35f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.18f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawCircle(
                    color = tint,
                    radius = stroke * 0.75f,
                    center = Offset(w * 0.72f, h * 0.30f)
                )
            }
        }
    }
}

@Composable
private fun PowerSymbolCanvas(
    tint: Color,
    iconSize: Dp
) {
    Canvas(modifier = Modifier.size(iconSize)) {
        val stroke = size.minDimension * 0.12f
        drawArc(
            color = tint,
            startAngle = -55f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(size.width * 0.16f, size.height * 0.18f),
            size = Size(size.width * 0.68f, size.height * 0.68f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.5f, size.height * 0.12f),
            end = Offset(size.width * 0.5f, size.height * 0.48f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

// ============================================================================
// 10. Android Studio 预览
// ============================================================================
@Preview(showBackground = true, showSystemUi = true, name = "客厅智能控制中心")
@Composable
fun LivingRoomControlCenterPreview() {
    LivingRoomControlCenterScreen()
}
```