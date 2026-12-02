### 设计思路

1. **视觉风格与色彩体系**：采用“暖灰极简建筑感”风格，以柔和的米白（`#F5F4F0`）作为画布底色，搭配高对比度的深岩灰渐变环境主卡（`#1C222B` → `#293340`）建立清晰的首屏视觉锚点；设备卡片按功能赋予低饱和语义强调色（主灯暖琥珀、空调冰川青、窗帘胡桃棕、净化器森系绿），在激活与待机态之间形成细腻的色彩过渡。
2. **信息层级与空间节奏**：页面自上而下遵循“环境感知 → 场景一键联动 → 单品精细调控 → 全局底栏兜底”的操作动线；采用 `24dp` 大圆角卡片、`14dp` 双列 Bento 网格间距与克制的细描边，确保信息密度与留白呼吸感兼得。
3. **动态交互与状态联动**：所有环境指标、场景选择、设备开关、亮度滑块、空调步进温控、窗帘三态及净化器档位均由 `remember` + `mutableStateOf` 驱动，并配合 `animateColorAsState`、`animateDpAsState`、`animateIntAsState` 实现平滑反馈；切换场景会自动联动四台设备预设状态，手动调节设备时则自动切换为“自定义”状态，底部悬浮总控栏实时统计运行设备数并支持一键全开/全关。
4. **工程自包含设计**：图标均采用 `Canvas` 原生矢量绘制，无需额外依赖 `material-icons-extended` 即可直接编译运行，同时保证视觉线条粗细与圆角风格高度统一。

```kotlin
package com.smarthome.livingroom

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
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
    val CanvasBackground = Color(0xFFF5F4F0)
    val CardSurface = Color(0xFFFFFFFF)
    val CardSurfaceInactive = Color(0xFFFAF9F6)
    val CardBorder = Color(0xFFE9E6DE)

    val HeroDarkStart = Color(0xFF1C222B)
    val HeroDarkEnd = Color(0xFF2B3645)
    val HeroGlassTile = Color(0x16FFFFFF)
    val HeroGlassBorder = Color(0x26FFFFFF)

    val TextPrimary = Color(0xFF1A1D21)
    val TextSecondary = Color(0xFF6E757E)
    val TextMuted = Color(0xFF9AA1AA)
    val TextOnDark = Color(0xFFF8F9FA)
    val TextOnDarkMuted = Color(0xFFA7B3C2)

    val LightAccent = Color(0xFFE6952E)
    val LightAccentSoft = Color(0xFFFFF4E3)

    val AcAccent = Color(0xFF248EA6)
    val AcAccentSoft = Color(0xFFE6F5F8)

    val CurtainAccent = Color(0xFF8C6B4F)
    val CurtainAccentSoft = Color(0xFFF5EFE9)

    val PurifierAccent = Color(0xFF349469)
    val PurifierAccentSoft = Color(0xFFE8F6EF)

    val StatusOnline = Color(0xFF39C27F)
    val DangerMuted = Color(0xFFD9534F)
    val TrackInactive = Color(0xFFE3E5E8)
}

// ============================================================================
// 2. 数据模型与 Mock 预设数据
// ============================================================================

enum class SceneMode(
    val title: String,
    val subtitle: String
) {
    HOME("回家", "明亮舒适"),
    CINEMA("观影", "沉浸微光"),
    GUEST("会客", "通透敞亮"),
    SLEEP("睡眠", "静谧安眠")
}

enum class CurtainAction(val label: String) {
    OPEN("开"),
    PAUSE("暂停"),
    CLOSE("合")
}

enum class PurifierLevel(val label: String) {
    QUIET("静音"),
    AUTO("自动"),
    TURBO("强力")
}

data class EnvironmentOverview(
    val temperatureC: Int,
    val humidityPercent: Int,
    val airQualityLabel: String,
    val pm25Value: Int,
    val onlineDeviceCount: Int
)

private val MockEnvironment = EnvironmentOverview(
    temperatureC = 24,
    humidityPercent = 52,
    airQualityLabel = "PM2.5 优",
    pm25Value = 18,
    onlineDeviceCount = 4
)

// ============================================================================
// 3. 主页面 Composable
// ============================================================================

@Composable
fun LivingRoomControlScreen() {
    // 场景状态（null 表示用户手动微调后的自定义状态）
    var selectedScene by remember { mutableStateOf<SceneMode?>(SceneMode.HOME) }

    // 主灯状态
    var lightOn by remember { mutableStateOf(true) }
    var lightBrightness by remember { mutableFloatStateOf(80f) }

    // 空调状态
    var acOn by remember { mutableStateOf(true) }
    var acTargetTemp by remember { mutableIntStateOf(24) }

    // 电动窗帘状态
    var curtainAction by remember { mutableStateOf(CurtainAction.OPEN) }

    // 空气净化器状态
    var purifierOn by remember { mutableStateOf(true) }
    var purifierLevel by remember { mutableStateOf(PurifierLevel.AUTO) }

    // 计算当前处于运行状态的设备数量
    val activeDeviceCount = listOf(
        lightOn,
        acOn,
        curtainAction == CurtainAction.OPEN,
        purifierOn
    ).count { it }

    val anyDeviceActive = activeDeviceCount > 0

    // 场景一键联动逻辑
    fun applyScene(scene: SceneMode) {
        selectedScene = scene
        when (scene) {
            SceneMode.HOME -> {
                lightOn = true
                lightBrightness = 80f
                acOn = true
                acTargetTemp = 24
                curtainAction = CurtainAction.OPEN
                purifierOn = true
                purifierLevel = PurifierLevel.AUTO
            }
            SceneMode.CINEMA -> {
                lightOn = true
                lightBrightness = 15f
                acOn = true
                acTargetTemp = 23
                curtainAction = CurtainAction.CLOSE
                purifierOn = true
                purifierLevel = PurifierLevel.QUIET
            }
            SceneMode.GUEST -> {
                lightOn = true
                lightBrightness = 100f
                acOn = true
                acTargetTemp = 22
                curtainAction = CurtainAction.OPEN
                purifierOn = true
                purifierLevel = PurifierLevel.TURBO
            }
            SceneMode.SLEEP -> {
                lightOn = false
                lightBrightness = 10f
                acOn = true
                acTargetTemp = 26
                curtainAction = CurtainAction.CLOSE
                purifierOn = true
                purifierLevel = PurifierLevel.QUIET
            }
        }
    }

    // 全局总控逻辑
    fun setAllDevicesPower(turnOn: Boolean) {
        selectedScene = if (turnOn) SceneMode.HOME else null
        lightOn = turnOn
        if (turnOn && lightBrightness < 20f) {
            lightBrightness = 80f
        }
        acOn = turnOn
        curtainAction = if (turnOn) CurtainAction.OPEN else CurtainAction.CLOSE
        purifierOn = turnOn
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            background = SmartHomeColors.CanvasBackground,
            surface = SmartHomeColors.CardSurface,
            primary = SmartHomeColors.HeroDarkStart
        )
    ) {
        Scaffold(
            containerColor = SmartHomeColors.CanvasBackground,
            bottomBar = {
                GlobalControlDock(
                    activeCount = activeDeviceCount,
                    totalCount = MockEnvironment.onlineDeviceCount,
                    anyDeviceActive = anyDeviceActive,
                    onMasterToggle = { setAllDevicesPower(!anyDeviceActive) },
                    onAllOn = { setAllDevicesPower(true) }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(
                        top = 12.dp,
                        bottom = innerPadding.calculateBottomPadding() + 20.dp
                    )
            ) {
                // 顶部标题栏
                TopRoomHeader(
                    onlineCount = MockEnvironment.onlineDeviceCount,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 模块 1：顶部环境概览区域
                EnvironmentOverviewCard(
                    overview = MockEnvironment,
                    activeCount = activeDeviceCount,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 模块 2：快捷场景模式横向切换栏
                SectionHeader(
                    title = "快捷场景",
                    trailingText = selectedScene?.let { "当前：${it.title}模式" } ?: "当前：自定义",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                SceneModeRow(
                    selectedScene = selectedScene,
                    onSelectScene = { applyScene(it) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 模块 3：核心设备控制双列网格
                SectionHeader(
                    title = "核心设备",
                    trailingText = "$activeDeviceCount/${MockEnvironment.onlineDeviceCount} 运行中",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 第一行：主灯 + 空调
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        MainLightDeviceCard(
                            isOn = lightOn,
                            brightness = lightBrightness,
                            onToggle = {
                                lightOn = it
                                selectedScene = null
                            },
                            onBrightnessChange = { value ->
                                lightBrightness = value
                                if (!lightOn && value > 0f) {
                                    lightOn = true
                                }
                                selectedScene = null
                            },
                            modifier = Modifier.weight(1f)
                        )

                        AirConditionerDeviceCard(
                            isOn = acOn,
                            targetTemp = acTargetTemp,
                            onToggle = {
                                acOn = it
                                selectedScene = null
                            },
                            onDecreaseTemp = {
                                if (acTargetTemp > 16) {
                                    acTargetTemp -= 1
                                    if (!acOn) acOn = true
                                    selectedScene = null
                                }
                            },
                            onIncreaseTemp = {
                                if (acTargetTemp < 30) {
                                    acTargetTemp += 1
                                    if (!acOn) acOn = true
                                    selectedScene = null
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 第二行：电动窗帘 + 空气净化器
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        MotorizedCurtainDeviceCard(
                            currentAction = curtainAction,
                            onSelectAction = { action ->
                                curtainAction = action
                                selectedScene = null
                            },
                            modifier = Modifier.weight(1f)
                        )

                        AirPurifierDeviceCard(
                            isOn = purifierOn,
                            level = purifierLevel,
                            onToggle = {
                                purifierOn = it
                                selectedScene = null
                            },
                            onSelectLevel = { level ->
                                purifierLevel = level
                                if (!purifierOn) purifierOn = true
                                selectedScene = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// 4. 顶部标题与环境概览子组件
// ============================================================================

@Composable
private fun TopRoomHeader(
    onlineCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "智能家居 · 客厅",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = SmartHomeColors.TextSecondary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "客厅控制中心",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SmartHomeColors.TextPrimary
            )
        }

        Surface(
            shape = CircleShape,
            color = SmartHomeColors.CardSurface,
            border = BorderStroke(1.dp, SmartHomeColors.CardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SmartHomeColors.StatusOnline)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${onlineCount}台在线",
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
    overview: EnvironmentOverview,
    activeCount: Int,
    modifier: Modifier = Modifier
) {
    val animatedActiveCount by animateIntAsState(
        targetValue = activeCount,
        animationSpec = tween(durationMillis = 300),
        label = "activeCountAnim"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = Color(0x2A1C222B),
                spotColor = Color(0x331C222B)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        SmartHomeColors.HeroDarkStart,
                        SmartHomeColors.HeroDarkEnd
                    )
                )
            )
            .border(
                width = 1.dp,
                color = SmartHomeColors.HeroGlassBorder,
                shape = RoundedCornerShape(28.dp)
            )
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "当前室内环境",
                        fontSize = 13.sp,
                        color = SmartHomeColors.TextOnDarkMuted,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${overview.temperatureC}°C",
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Light,
                            color = SmartHomeColors.TextOnDark,
                            lineHeight = 48.sp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SmartHomeColors.StatusOnline.copy(alpha = 0.18f),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = "体感舒适",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SmartHomeColors.StatusOnline,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // 右上角在线/运行摘要胶囊
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SmartHomeColors.HeroGlassTile,
                        border = BorderStroke(1.dp, SmartHomeColors.HeroGlassBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "在线设备",
                                fontSize = 11.sp,
                                color = SmartHomeColors.TextOnDarkMuted
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${overview.onlineDeviceCount} 台",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SmartHomeColors.TextOnDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 底部三项核心环境指标
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EnvironmentMetricTile(
                    label = "相对湿度",
                    value = "${overview.humidityPercent}%",
                    subLabel = "温润适宜",
                    modifier = Modifier.weight(1f)
                )
                EnvironmentMetricTile(
                    label = "空气质量",
                    value = overview.airQualityLabel,
                    subLabel = "${overview.pm25Value} μg/m³",
                    valueColor = SmartHomeColors.StatusOnline,
                    modifier = Modifier.weight(1f)
                )
                EnvironmentMetricTile(
                    label = "设备状态",
                    value = "${animatedActiveCount} 台开启",
                    subLabel = "共 ${overview.onlineDeviceCount} 台在线",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EnvironmentMetricTile(
    label: String,
    value: String,
    subLabel: String,
    modifier: Modifier = Modifier,
    valueColor: Color = SmartHomeColors.TextOnDark
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SmartHomeColors.HeroGlassTile)
            .border(1.dp, SmartHomeColors.HeroGlassBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = SmartHomeColors.TextOnDarkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subLabel,
            fontSize = 10.sp,
            color = SmartHomeColors.TextOnDarkMuted.copy(alpha = 0.8f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    trailingText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = SmartHomeColors.TextPrimary
        )
        Text(
            text = trailingText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = SmartHomeColors.TextSecondary
        )
    }
}

// ============================================================================
// 5. 快捷场景模式横向切换栏
// ============================================================================

@Composable
private fun SceneModeRow(
    selectedScene: SceneMode?,
    onSelectScene: (SceneMode) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(SceneMode.entries) { scene ->
            val isSelected = selectedScene == scene
            SceneModePill(
                scene = scene,
                selected = isSelected,
                onClick = { onSelectScene(scene) }
            )
        }
    }
}

@Composable
private fun SceneModePill(
    scene: SceneMode,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) SmartHomeColors.HeroDarkStart else SmartHomeColors.CardSurface,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "sceneBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) SmartHomeColors.HeroDarkStart else SmartHomeColors.CardBorder,
        animationSpec = tween(durationMillis = 240),
        label = "sceneBorder"
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) SmartHomeColors.TextOnDark else SmartHomeColors.TextPrimary,
        animationSpec = tween(durationMillis = 240),
        label = "sceneTitle"
    )
    val subtitleColor by animateColorAsState(
        targetValue = if (selected) SmartHomeColors.TextOnDarkMuted else SmartHomeColors.TextSecondary,
        animationSpec = tween(durationMillis = 240),
        label = "sceneSub"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) SmartHomeColors.LightAccent else SmartHomeColors.TextPrimary,
        animationSpec = tween(durationMillis = 240),
        label = "sceneIcon"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (selected) 6.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) Color.White.copy(alpha = 0.12f)
                        else SmartHomeColors.CanvasBackground
                    ),
                contentAlignment = Alignment.Center
            ) {
                SceneIcon(
                    scene = scene,
                    tint = iconTint,
                    size = 18.dp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = scene.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor
                )
                Text(
                    text = scene.subtitle,
                    fontSize = 11.sp,
                    color = subtitleColor
                )
            }
        }
    }
}

// ============================================================================
// 6. 核心设备控制双列网格卡片
// ============================================================================

@Composable
private fun DeviceCardContainer(
    isActive: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isActive) SmartHomeColors.CardSurface else SmartHomeColors.CardSurfaceInactive,
        animationSpec = tween(250),
        label = "cardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) accentColor.copy(alpha = 0.35f) else SmartHomeColors.CardBorder,
        animationSpec = tween(250),
        label = "cardBorder"
    )

    Surface(
        modifier = modifier.height(216.dp),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isActive) 4.dp else 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            content()
        }
    }
}

/**
 * 设备卡片 1：客厅主灯（开关 + 亮度百分比滑块实时调节）
 */
@Composable
private fun MainLightDeviceCard(
    isOn: Boolean,
    brightness: Float,
    onToggle: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val brightnessPercent = brightness.roundToInt()
    val iconBg by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.LightAccentSoft else SmartHomeColors.CanvasBackground,
        animationSpec = tween(250),
        label = "lightIconBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.LightAccent else SmartHomeColors.TextMuted,
        animationSpec = tween(250),
        label = "lightIconTint"
    )

    DeviceCardContainer(
        isActive = isOn,
        accentColor = SmartHomeColors.LightAccent,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 顶部图标与开关
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    BulbIcon(tint = iconTint, size = 20.dp)
                }

                MinimalToggleSwitch(
                    checked = isOn,
                    activeColor = SmartHomeColors.LightAccent,
                    onCheckedChange = onToggle
                )
            }

            // 中部名称与状态
            Column {
                Text(
                    text = "客厅主灯",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = SmartHomeColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isOn) "暖白光 · 亮度 ${brightnessPercent}%" else "已关闭",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isOn) SmartHomeColors.LightAccent else SmartHomeColors.TextMuted
                )
            }

            // 底部亮度滑块
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "亮度调节",
                        fontSize = 11.sp,
                        color = SmartHomeColors.TextSecondary
                    )
                    Text(
                        text = "${if (isOn) brightnessPercent else 0}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isOn) SmartHomeColors.TextPrimary else SmartHomeColors.TextMuted
                    )
                }
                Slider(
                    value = if (isOn) brightness else 0f,
                    onValueChange = onBrightnessChange,
                    valueRange = 0f..100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = if (isOn) SmartHomeColors.LightAccent else SmartHomeColors.TextMuted,
                        activeTrackColor = SmartHomeColors.LightAccent,
                        inactiveTrackColor = SmartHomeColors.TrackInactive
                    )
                )
            }
        }
    }
}

/**
 * 设备卡片 2：客厅空调（开关 + 温度加减按钮与目标温度显示）
 */
@Composable
private fun AirConditionerDeviceCard(
    isOn: Boolean,
    targetTemp: Int,
    onToggle: (Boolean) -> Unit,
    onDecreaseTemp: () -> Unit,
    onIncreaseTemp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconBg by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.AcAccentSoft else SmartHomeColors.CanvasBackground,
        animationSpec = tween(250),
        label = "acIconBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.AcAccent else SmartHomeColors.TextMuted,
        animationSpec = tween(250),
        label = "acIconTint"
    )

    DeviceCardContainer(
        isActive = isOn,
        accentColor = SmartHomeColors.AcAccent,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 顶部图标与开关
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    SnowflakeIcon(tint = iconTint, size = 20.dp)
                }

                MinimalToggleSwitch(
                    checked = isOn,
                    activeColor = SmartHomeColors.AcAccent,
                    onCheckedChange = onToggle
                )
            }

            // 中部名称与模式
            Column {
                Text(
                    text = "客厅空调",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = SmartHomeColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isOn) "制冷模式 · 恒温中" else "已待机",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isOn) SmartHomeColors.AcAccent else SmartHomeColors.TextMuted
                )
            }

            // 底部温度步进控制器
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SmartHomeColors.CanvasBackground)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleStepButton(
                    symbol = "−",
                    enabled = targetTemp > 16,
                    onClick = onDecreaseTemp
                )

                AnimatedContent(
                    targetState = targetTemp,
                    label = "acTempAnim"
                ) { temp ->
                    Text(
                        text = "${temp}°C",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOn) SmartHomeColors.TextPrimary else SmartHomeColors.TextMuted
                    )
                }

                CircleStepButton(
                    symbol = "+",
                    enabled = targetTemp < 30,
                    onClick = onIncreaseTemp
                )
            }
        }
    }
}

@Composable
private fun CircleStepButton(
    symbol: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = SmartHomeColors.CardSurface,
        border = BorderStroke(1.dp, SmartHomeColors.CardBorder),
        modifier = Modifier.size(32.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (enabled) SmartHomeColors.TextPrimary else SmartHomeColors.TextMuted
            )
        }
    }
}

/**
 * 设备卡片 3：电动窗帘（开 / 暂停 / 合 三态切换 + 动态开合预览条）
 */
@Composable
private fun MotorizedCurtainDeviceCard(
    currentAction: CurtainAction,
    onSelectAction: (CurtainAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = currentAction != CurtainAction.CLOSE
    val openProgress by animateFloatAsState(
        targetValue = when (currentAction) {
            CurtainAction.OPEN -> 1f
            CurtainAction.PAUSE -> 0.5f
            CurtainAction.CLOSE -> 0f
        },
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "curtainProgress"
    )

    val statusText = when (currentAction) {
        CurtainAction.OPEN -> "已完全开启 · 100%"
        CurtainAction.PAUSE -> "已暂停 · 50%"
        CurtainAction.CLOSE -> "已完全闭合 · 0%"
    }

    DeviceCardContainer(
        isActive = isActive,
        accentColor = SmartHomeColors.CurtainAccent,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 顶部图标与开合进度视觉条
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) SmartHomeColors.CurtainAccentSoft
                            else SmartHomeColors.CanvasBackground
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    CurtainIcon(
                        tint = if (isActive) SmartHomeColors.CurtainAccent else SmartHomeColors.TextMuted,
                        size = 20.dp
                    )
                }

                // 迷你窗帘开合动画示意条
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(SmartHomeColors.CanvasBackground)
                        .border(1.dp, SmartHomeColors.CardBorder, CircleShape)
                ) {
                    val drapeFraction = ((1f - openProgress) / 2f).coerceIn(0.08f, 0.5f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(drapeFraction)
                            .height(10.dp)
                            .align(Alignment.CenterStart)
                            .background(SmartHomeColors.CurtainAccent)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(drapeFraction)
                            .height(10.dp)
                            .align(Alignment.CenterEnd)
                            .background(SmartHomeColors.CurtainAccent)
                    )
                }
            }

            // 中部名称与状态
            Column {
                Text(
                    text = "电动窗帘",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = SmartHomeColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isActive) SmartHomeColors.CurtainAccent else SmartHomeColors.TextMuted
                )
            }

            // 底部三态分段切换栏（开 / 暂停 / 合）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SmartHomeColors.CanvasBackground)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CurtainAction.entries.forEach { action ->
                    val selected = currentAction == action
                    val chipBg by animateColorAsState(
                        targetValue = if (selected) SmartHomeColors.CurtainAccent else Color.Transparent,
                        animationSpec = tween(220),
                        label = "curtainChipBg"
                    )
                    val chipText by animateColorAsState(
                        targetValue = if (selected) Color.White else SmartHomeColors.TextSecondary,
                        animationSpec = tween(220),
                        label = "curtainChipText"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(chipBg)
                            .clickable { onSelectAction(action) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = action.label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = chipText
                        )
                    }
                }
            }
        }
    }
}

/**
 * 设备卡片 4：空气净化器（开关 + 档位切换）
 */
@Composable
private fun AirPurifierDeviceCard(
    isOn: Boolean,
    level: PurifierLevel,
    onToggle: (Boolean) -> Unit,
    onSelectLevel: (PurifierLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    val iconBg by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.PurifierAccentSoft else SmartHomeColors.CanvasBackground,
        animationSpec = tween(250),
        label = "purifierIconBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isOn) SmartHomeColors.PurifierAccent else SmartHomeColors.TextMuted,
        animationSpec = tween(250),
        label = "purifierIconTint"
    )

    DeviceCardContainer(
        isActive = isOn,
        accentColor = SmartHomeColors.PurifierAccent,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 顶部图标与开关
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    PurifierWaveIcon(tint = iconTint, size = 20.dp)
                }

                MinimalToggleSwitch(
                    checked = isOn,
                    activeColor = SmartHomeColors.PurifierAccent,
                    onCheckedChange = onToggle
                )
            }

            // 中部名称与状态
            Column {
                Text(
                    text = "空气净化器",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = SmartHomeColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isOn) "${level.label}档 · 滤芯 86%" else "已关闭",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isOn) SmartHomeColors.PurifierAccent else SmartHomeColors.TextMuted
                )
            }

            // 底部档位切换（静音 / 自动 / 强力）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SmartHomeColors.CanvasBackground)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PurifierLevel.entries.forEach { item ->
                    val selected = isOn && level == item
                    val chipBg by animateColorAsState(
                        targetValue = if (selected) SmartHomeColors.PurifierAccent else Color.Transparent,
                        animationSpec = tween(220),
                        label = "purifierChipBg"
                    )
                    val chipText by animateColorAsState(
                        targetValue = if (selected) Color.White else SmartHomeColors.TextSecondary,
                        animationSpec = tween(220),
                        label = "purifierChipText"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(chipBg)
                            .clickable { onSelectLevel(item) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = chipText
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// 7. 底部全局一键总控栏
// ============================================================================

@Composable
private fun GlobalControlDock(
    activeCount: Int,
    totalCount: Int,
    anyDeviceActive: Boolean,
    onMasterToggle: () -> Unit,
    onAllOn: () -> Unit
) {
    val masterButtonBg by animateColorAsState(
        targetValue = if (anyDeviceActive) SmartHomeColors.HeroDarkStart else SmartHomeColors.PurifierAccent,
        animationSpec = tween(260),
        label = "masterBtnBg"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = Color(0x1F000000),
                    spotColor = Color(0x24000000)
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
                // 左侧全局状态
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (anyDeviceActive) SmartHomeColors.PurifierAccentSoft
                                else SmartHomeColors.CanvasBackground
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        PowerIcon(
                            tint = if (anyDeviceActive) SmartHomeColors.PurifierAccent else SmartHomeColors.TextMuted,
                            size = 20.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (anyDeviceActive) "${activeCount}/${totalCount} 设备运行中" else "客厅已全部休眠",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SmartHomeColors.TextPrimary
                        )
                        Text(
                            text = if (anyDeviceActive) "点击右侧可一键全关" else "点击一键唤醒全部设备",
                            fontSize = 11.sp,
                            color = SmartHomeColors.TextSecondary
                        )
                    }
                }

                // 右侧快捷操作组
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (anyDeviceActive && activeCount < totalCount) {
                        Surface(
                            onClick = onAllOn,
                            shape = RoundedCornerShape(16.dp),
                            color = SmartHomeColors.CanvasBackground,
                            border = BorderStroke(1.dp, SmartHomeColors.CardBorder)
                        ) {
                            Text(
                                text = "全开",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SmartHomeColors.TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onMasterToggle,
                        shape = RoundedCornerShape(16.dp),
                        color = masterButtonBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PowerIcon(
                                tint = Color.White,
                                size = 14.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (anyDeviceActive) "一键全关" else "一键全开",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 8. 通用精致开关与自定义矢量图标（零外部图标库依赖）
// ============================================================================

@Composable
private fun MinimalToggleSwitch(
    checked: Boolean,
    activeColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) activeColor else SmartHomeColors.TrackInactive,
        animationSpec = tween(durationMillis = 220),
        label = "switchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 2.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "switchThumb"
    )

    Box(
        modifier = Modifier
            .width(44.dp)
            .height(26.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .shadow(elevation = 2.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
private fun SceneIcon(
    scene: SceneMode,
    tint: Color,
    size: Dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height

        when (scene) {
            SceneMode.HOME -> {
                val roof = Path().apply {
                    moveTo(w * 0.14f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.86f, h * 0.50f)
                }
                drawPath(roof, color = tint, style = stroke)
                val body = Path().apply {
                    moveTo(w * 0.25f, h * 0.44f)
                    lineTo(w * 0.25f, h * 0.84f)
                    lineTo(w * 0.75f, h * 0.84f)
                    lineTo(w * 0.75f, h * 0.44f)
                }
                drawPath(body, color = tint, style = stroke)
            }
            SceneMode.CINEMA -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.14f, h * 0.22f),
                    size = Size(w * 0.72f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = stroke
                )
                val play = Path().apply {
                    moveTo(w * 0.43f, h * 0.37f)
                    lineTo(w * 0.63f, h * 0.50f)
                    lineTo(w * 0.43f, h * 0.63f)
                    close()
                }
                drawPath(play, color = tint)
            }
            SceneMode.GUEST -> {
                drawCircle(
                    color = tint,
                    radius = w * 0.14f,
                    center = Offset(w * 0.38f, h * 0.34f),
                    style = stroke
                )
                drawCircle(
                    color = tint,
                    radius = w * 0.11f,
                    center = Offset(w * 0.68f, h * 0.38f),
                    style = stroke
                )
                val leftBody = Path().apply {
                    moveTo(w * 0.16f, h * 0.80f)
                    quadraticTo(w * 0.38f, h * 0.56f, w * 0.60f, h * 0.80f)
                }
                drawPath(leftBody, color = tint, style = stroke)
                val rightBody = Path().apply {
                    moveTo(w * 0.58f, h * 0.78f)
                    quadraticTo(w * 0.72f, h * 0.60f, w * 0.86f, h * 0.78f)
                }
                drawPath(rightBody, color = tint, style = stroke)
            }
            SceneMode.SLEEP -> {
                val moon = Path().apply {
                    moveTo(w * 0.64f, h * 0.18f)
                    cubicTo(
                        w * 0.36f, h * 0.22f,
                        w * 0.28f, h * 0.56f,
                        w * 0.50f, h * 0.76f
                    )
                    cubicTo(
                        w * 0.64f, h * 0.86f,
                        w * 0.80f, h * 0.78f,
                        w * 0.84f, h * 0.66f
                    )
                    cubicTo(
                        w * 0.62f, h * 0.70f,
                        w * 0.48f, h * 0.46f,
                        w * 0.64f, h * 0.18f
                    )
                    close()
                }
                drawPath(moon, color = tint, style = stroke)
            }
        }
    }
}

@Composable
private fun BulbIcon(tint: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(
            color = tint,
            radius = w * 0.27f,
            center = Offset(w * 0.5f, h * 0.40f),
            style = stroke
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.38f, h * 0.74f),
            end = Offset(w * 0.62f, h * 0.74f),
            strokeWidth = w * 0.095f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.42f, h * 0.86f),
            end = Offset(w * 0.58f, h * 0.86f),
            strokeWidth = w * 0.095f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun SnowflakeIcon(tint: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val radius = this.size.minDimension * 0.38f
        val sw = this.size.minDimension * 0.09f

        for (i in 0 until 6) {
            val angle = Math.toRadians((i * 60).toDouble())
            val endX = cx + (radius * cos(angle)).toFloat()
            val endY = cy + (radius * sin(angle)).toFloat()
            drawLine(
                color = tint,
                start = Offset(cx, cy),
                end = Offset(endX, endY),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
        }
        drawCircle(color = tint, radius = sw * 0.9f, center = Offset(cx, cy))
    }
}

@Composable
private fun CurtainIcon(tint: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // 顶部滑轨
        drawLine(
            color = tint,
            start = Offset(w * 0.12f, h * 0.20f),
            end = Offset(w * 0.88f, h * 0.20f),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
        // 左侧窗帘
        val leftDrape = Path().apply {
            moveTo(w * 0.22f, h * 0.20f)
            lineTo(w * 0.22f, h * 0.82f)
            lineTo(w * 0.44f, h * 0.82f)
            quadraticTo(w * 0.36f, h * 0.52f, w * 0.42f, h * 0.20f)
        }
        drawPath(leftDrape, color = tint, style = stroke)
        // 右侧窗帘
        val rightDrape = Path().apply {
            moveTo(w * 0.78f, h * 0.20f)
            lineTo(w * 0.78f, h * 0.82f)
            lineTo(w * 0.56f, h * 0.82f)
            quadraticTo(w * 0.64f, h * 0.52f, w * 0.58f, h * 0.20f)
        }
        drawPath(rightDrape, color = tint, style = stroke)
    }
}

@Composable
private fun PurifierWaveIcon(tint: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round)

        val rows = listOf(0.30f, 0.52f, 0.74f)
        rows.forEachIndexed { idx, yFraction ->
            val y = h * yFraction
            val endX = if (idx == 1) w * 0.86f else w * 0.74f
            val path = Path().apply {
                moveTo(w * 0.14f, y)
                quadraticTo(w * 0.34f, y - h * 0.09f, w * 0.50f, y)
                quadraticTo(w * 0.66f, y + h * 0.09f, endX, y)
            }
            drawPath(path, color = tint, style = stroke)
        }
    }
}

@Composable
private fun PowerIcon(tint: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.12f

        drawArc(
            color = tint,
            startAngle = -55f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(w * 0.16f, h * 0.18f),
            size = Size(w * 0.68f, h * 0.68f),
            style = Stroke(width = sw, cap = StrokeCap.Round)
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.12f),
            end = Offset(w * 0.50f, h * 0.48f),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
    }
}

// ============================================================================
// 9. Compose Preview
// ============================================================================

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LivingRoomControlScreenPreview() {
    LivingRoomControlScreen()
}
```