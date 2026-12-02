### 设计思路

本页面采用 **现代北欧智能家居（Modern Warm Minimalist）** 视觉语言，以柔和的浅灰白（`#F4F6F9`）作为画布基底，搭配纯白（`#FFFFFF`）卡片与 `1.dp` 极细微边框营造通透且有层次的空间秩序；针对不同设备赋予语义化微光色调（主灯暖琥珀、空调冰川蓝、窗帘鼠尾草绿、净化器薄荷青），让设备开启态一目了然。页面排版遵循“**全局感知 → 场景联动 → 精细控制 → 全局兜底**”的信息流：顶部环境概览卡集中呈现温湿度、PM2.5 与实时运行设备数；横向场景栏支持“回家、观影、会客、睡眠”一键切换并联动下方 2×2 核心设备网格平滑过渡；卡片内部提供滑块调光、步进控温、三态分段窗帘控制及风速档位调节，并在底部常驻悬浮全局总控栏实现一键全开/全关。

---

```kotlin
package com.smarthome.livingroom

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// ==========================================
// 1. 设计规范与配色常量
// ==========================================

private object SmartHomeColors {
    val Background = Color(0xFFF4F6F9)
    val CardSurface = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFE8ECF2)
    val SubtleSurface = Color(0xFFF1F4F9)

    val TextPrimary = Color(0xFF111827)
    val TextSecondary = Color(0xFF6B7280)
    val TextMuted = Color(0xFF9CA3AF)

    val BrandDark = Color(0xFF1E293B)
    val BrandDarkSecondary = Color(0xFF334155)

    // 设备语义色
    val LightAccent = Color(0xFFF59E0B)
    val LightTint = Color(0xFFFFFBEB)
    val LightBorder = Color(0xFFFDE68A)

    val AcAccent = Color(0xFF3B82F6)
    val AcTint = Color(0xFFEFF6FF)
    val AcBorder = Color(0xFFBFDBFE)

    val CurtainAccent = Color(0xFF10B981)
    val CurtainTint = Color(0xFFECFDF5)
    val CurtainBorder = Color(0xFFA7F3D0)

    val PurifierAccent = Color(0xFF06B6D4)
    val PurifierTint = Color(0xFFECFEFF)
    val PurifierBorder = Color(0xFFA5F3FC)

    val StatusGood = Color(0xFF10B981)
    val DangerAccent = Color(0xFFEF4444)
}

// ==========================================
// 2. 数据模型与 Mock 数据
// ==========================================

enum class SceneMode(
    val title: String,
    val subtitle: String
) {
    HOME("回家", "明亮舒适"),
    MOVIE("观影", "沉浸暗光"),
    GUEST("会客", "通透迎宾"),
    SLEEP("睡眠", "静谧助眠")
}

enum class CurtainState(val label: String) {
    OPEN("开"),
    PAUSED("暂停"),
    CLOSED("合")
}

enum class PurifierGear(val label: String) {
    LOW("低速"),
    AUTO("自动"),
    HIGH("高速")
}

data class EnvironmentMetrics(
    val roomName: String,
    val temperatureCelsius: Int,
    val humidityPercent: Int,
    val pm25Value: Int,
    val airQualityLabel: String,
    val totalOnlineDevices: Int
)

data class LivingRoomControlState(
    val selectedScene: SceneMode? = SceneMode.HOME,
    val isMainLightOn: Boolean = true,
    val mainLightBrightness: Int = 85,
    val isAcOn: Boolean = true,
    val acTargetTemp: Int = 24,
    val curtainState: CurtainState = CurtainState.OPEN,
    val isPurifierOn: Boolean = true,
    val purifierGear: PurifierGear = PurifierGear.AUTO
) {
    val activeDeviceCount: Int
        get() {
            var count = 0
            if (isMainLightOn) count++
            if (isAcOn) count++
            if (curtainState == CurtainState.OPEN) count++
            if (isPurifierOn) count++
            return count
        }

    val hasAnyDeviceActive: Boolean
        get() = isMainLightOn || isAcOn || isPurifierOn || curtainState == CurtainState.OPEN
}

private object LivingRoomMockData {
    val environment = EnvironmentMetrics(
        roomName = "客厅",
        temperatureCelsius = 24,
        humidityPercent = 52,
        pm25Value = 16,
        airQualityLabel = "PM2.5 优",
        totalOnlineDevices = 4
    )

    fun stateForScene(scene: SceneMode): LivingRoomControlState {
        return when (scene) {
            SceneMode.HOME -> LivingRoomControlState(
                selectedScene = SceneMode.HOME,
                isMainLightOn = true,
                mainLightBrightness = 85,
                isAcOn = true,
                acTargetTemp = 24,
                curtainState = CurtainState.OPEN,
                isPurifierOn = true,
                purifierGear = PurifierGear.AUTO
            )

            SceneMode.MOVIE -> LivingRoomControlState(
                selectedScene = SceneMode.MOVIE,
                isMainLightOn = true,
                mainLightBrightness = 18,
                isAcOn = true,
                acTargetTemp = 23,
                curtainState = CurtainState.CLOSED,
                isPurifierOn = true,
                purifierGear = PurifierGear.LOW
            )

            SceneMode.GUEST -> LivingRoomControlState(
                selectedScene = SceneMode.GUEST,
                isMainLightOn = true,
                mainLightBrightness = 100,
                isAcOn = true,
                acTargetTemp = 24,
                curtainState = CurtainState.OPEN,
                isPurifierOn = true,
                purifierGear = PurifierGear.HIGH
            )

            SceneMode.SLEEP -> LivingRoomControlState(
                selectedScene = SceneMode.SLEEP,
                isMainLightOn = false,
                mainLightBrightness = 15,
                isAcOn = true,
                acTargetTemp = 26,
                curtainState = CurtainState.CLOSED,
                isPurifierOn = true,
                purifierGear = PurifierGear.LOW
            )
        }
    }
}

// ==========================================
// 3. 主页面 Composable
// ==========================================

@Composable
fun LivingRoomControlScreen() {
    val environment = remember { LivingRoomMockData.environment }
    var controlState by remember {
        mutableStateOf(LivingRoomMockData.stateForScene(SceneMode.HOME))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SmartHomeColors.Background,
        bottomBar = {
            GlobalMasterControlBar(
                activeCount = controlState.activeDeviceCount,
                totalCount = environment.totalOnlineDevices,
                hasAnyActive = controlState.hasAnyDeviceActive,
                onToggleMaster = {
                    controlState = if (controlState.hasAnyDeviceActive) {
                        controlState.copy(
                            selectedScene = null,
                            isMainLightOn = false,
                            isAcOn = false,
                            curtainState = CurtainState.CLOSED,
                            isPurifierOn = false
                        )
                    } else {
                        LivingRoomMockData.stateForScene(SceneMode.HOME)
                    }
                },
                onQuickTurnAllOn = {
                    controlState = LivingRoomMockData.stateForScene(SceneMode.HOME)
                }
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
                    bottom = innerPadding.calculateBottomPadding() + 16.dp
                )
        ) {
            // 顶部标题与状态副标
            HeaderSection(
                roomName = environment.roomName,
                activeCount = controlState.activeDeviceCount,
                totalCount = environment.totalOnlineDevices
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 1. 顶部环境概览区域
            EnvironmentOverviewCard(
                metrics = environment,
                activeDeviceCount = controlState.activeDeviceCount,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // 2. 快捷场景模式横向切换栏
            SectionTitleRow(
                title = "快捷场景",
                trailingText = controlState.selectedScene?.subtitle ?: "自定义模式",
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            SceneModeSelectorRow(
                selectedScene = controlState.selectedScene,
                onSelectScene = { scene ->
                    controlState = LivingRoomMockData.stateForScene(scene)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 3. 核心设备控制双列网格
            SectionTitleRow(
                title = "核心设备",
                trailingText = "${environment.totalOnlineDevices} 台在线",
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            DeviceControlGrid(
                state = controlState,
                onToggleMainLight = { isOn ->
                    controlState = controlState.copy(
                        selectedScene = null,
                        isMainLightOn = isOn,
                        mainLightBrightness = if (isOn && controlState.mainLightBrightness == 0) 60 else controlState.mainLightBrightness
                    )
                },
                onBrightnessChange = { brightness ->
                    controlState = controlState.copy(
                        selectedScene = null,
                        isMainLightOn = brightness > 0,
                        mainLightBrightness = brightness
                    )
                },
                onToggleAc = { isOn ->
                    controlState = controlState.copy(
                        selectedScene = null,
                        isAcOn = isOn
                    )
                },
                onAcTempDelta = { delta ->
                    val nextTemp = (controlState.acTargetTemp + delta).coerceIn(16, 30)
                    controlState = controlState.copy(
                        selectedScene = null,
                        isAcOn = true,
                        acTargetTemp = nextTemp
                    )
                },
                onCurtainStateChange = { nextState ->
                    controlState = controlState.copy(
                        selectedScene = null,
                        curtainState = nextState
                    )
                },
                onTogglePurifier = { isOn ->
                    controlState = controlState.copy(
                        selectedScene = null,
                        isPurifierOn = isOn
                    )
                },
                onPurifierGearChange = { gear ->
                    controlState = controlState.copy(
                        selectedScene = null,
                        isPurifierOn = true,
                        purifierGear = gear
                    )
                },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

// ==========================================
// 4. 顶部区域与环境概览卡片
// ==========================================

@Composable
private fun HeaderSection(
    roomName: String,
    activeCount: Int,
    totalCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "SMART LIVING",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp,
                color = SmartHomeColors.TextMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${roomName}控制中心",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SmartHomeColors.TextPrimary
            )
        }

        // 实时运行状态胶囊
        val dotColor by animateColorAsState(
            targetValue = if (activeCount > 0) SmartHomeColors.StatusGood else SmartHomeColors.TextMuted,
            animationSpec = tween(300),
            label = "HeaderStatusDot"
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = SmartHomeColors.CardSurface,
            border = BorderStroke(1.dp, SmartHomeColors.CardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                AnimatedContent(
                    targetState = activeCount,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                    label = "HeaderActiveCount"
                ) { count ->
                    Text(
                        text = if (count > 0) "运行 $count/$totalCount" else "全屋待机",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SmartHomeColors.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun EnvironmentOverviewCard(
    metrics: EnvironmentMetrics,
    activeDeviceCount: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = SmartHomeColors.CardSurface,
        border = BorderStroke(1.dp, SmartHomeColors.CardBorder),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFF8FAFC)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "当前室内环境",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SmartHomeColors.TextSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SmartHomeColors.CurtainTint
                    ) {
                        Text(
                            text = "舒适宜居",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SmartHomeColors.CurtainAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EnvironmentMetricItem(
                        value = "${metrics.temperatureCelsius}°C",
                        label = "当前温度",
                        accentColor = SmartHomeColors.AcAccent,
                        icon = { ThermometerIcon(tint = SmartHomeColors.AcAccent) },
                        modifier = Modifier.weight(1f)
                    )
                    VerticalMetricDivider()
                    EnvironmentMetricItem(
                        value = "${metrics.humidityPercent}%",
                        label = "相对湿度",
                        accentColor = SmartHomeColors.PurifierAccent,
                        icon = { DropletIcon(tint = SmartHomeColors.PurifierAccent) },
                        modifier = Modifier.weight(1f)
                    )
                    VerticalMetricDivider()
                    EnvironmentMetricItem(
                        value = "优",
                        label = "PM2.5 ${metrics.pm25Value}",
                        accentColor = SmartHomeColors.CurtainAccent,
                        icon = { LeafAirIcon(tint = SmartHomeColors.CurtainAccent) },
                        modifier = Modifier.weight(1f)
                    )
                    VerticalMetricDivider()
                    EnvironmentMetricItem(
                        value = "${metrics.totalOnlineDevices}台",
                        label = "已开 ${activeDeviceCount} 台",
                        accentColor = SmartHomeColors.LightAccent,
                        icon = { DevicesOnlineIcon(tint = SmartHomeColors.LightAccent) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EnvironmentMetricItem(
    value: String,
    label: String,
    accentColor: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = SmartHomeColors.TextPrimary,
            maxLines = 1,
            overflow = Text