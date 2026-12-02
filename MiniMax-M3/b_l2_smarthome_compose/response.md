设计采用“深色玻璃拟态 + 青绿色能源强调”的客厅控制中心风格：背景以低饱和蓝黑渐变营造安静的智能家居氛围，关键数据通过大字号和微光建立层级。场景切换会驱动设备卡片状态平滑联动，并辅以局部高亮、进度轨道与按压反馈，让操作结果清晰可见。整体使用 8dp 间距体系、20–28dp 圆角和双列自适应卡片布局，在保证信息密度的同时保留足够留白；底部总控栏提供全局关闭、恢复默认与安全状态入口。

```kotlin
package com.example.livingroomcontrol

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeviceHub
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Living
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Window
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val LivingRoomColors = object {
    val BackgroundTop = Color(0xFF17262C)
    val BackgroundBottom = Color(0xFF091113)
    val Surface = Color(0xFF182629)
    val SurfaceElevated = Color(0xFF203237)
    val SurfaceMuted = Color(0xFF24363A)
    val Primary = Color(0xFF70E6C1)
    val PrimarySoft = Color(0xFF3CBF9B)
    val PrimaryGlow = Color(0x3370E6C1)
    val Secondary = Color(0xFF8CB4FF)
    val TextPrimary = Color(0xFFF1F8F6)
    val TextSecondary = Color(0xFFA8BCB8)
    val TextMuted = Color(0xFF708783)
    val Border = Color(0x1FFFFFFF)
    val Warning = Color(0xFFFFC56D)
    val Danger = Color(0xFFFF8D86)
    val WindowBlue = Color(0xFF91BFFF)
}

private data class SceneMode(
    val name: String,
    val subtitle: String,
    val icon: ImageVector,
    val deviceStates: DeviceStates
)

private data class DeviceStates(
    val lightOn: Boolean,
    val brightness: Float,
    val acOn: Boolean,
    val acTemperature: Int,
    val curtainState: Int,
    val purifierOn: Boolean,
    val purifierLevel: Int
)

private val DefaultStates = DeviceStates(
    lightOn = true,
    brightness = 0.72f,
    acOn = true,
    acTemperature = 24,
    curtainState = 1,
    purifierOn = true,
    purifierLevel = 2
)

private val HomeStates = DeviceStates(
    lightOn = true,
    brightness = 0.82f,
    acOn = true,
    acTemperature = 24,
    curtainState = 1,
    purifierOn = true,
    purifierLevel = 2
)

private val MovieStates = DeviceStates(
    lightOn = true,
    brightness = 0.18f,
    acOn = true,
    acTemperature = 23,
    curtainState = 2,
    purifierOn = false,
    purifierLevel = 1
)

private val MeetingStates = DeviceStates(
    lightOn = true,
    brightness = 0.90f,
    acOn = true,
    acTemperature = 23,
    curtainState = 1,
    purifierOn = true,
    purifierLevel = 3
)

private val SleepStates = DeviceStates(
    lightOn = false,
    brightness = 0.08f,
    acOn = true,
    acTemperature = 26,
    curtainState = 2,
    purifierOn = false,
    purifierLevel = 1
)

private val Scenes = listOf(
    SceneMode("回家", "舒适迎宾", Icons.Outlined.Home, HomeStates),
    SceneMode("观影", "沉浸影院", Icons.Outlined.Movie, MovieStates),
    SceneMode("会客", "明亮会客", Icons.Outlined.People, MeetingStates),
    SceneMode("睡眠", "静谧助眠", Icons.Outlined.Bedtime, SleepStates)
)

@Composable
fun LivingRoomControlScreen() {
    var selectedSceneIndex by remember { mutableIntStateOf(0) }
    var isGlobalOn by remember { mutableStateOf(true) }
    var deviceStates by remember { mutableStateOf(DefaultStates) }
    var showAllDevices by remember { mutableStateOf(false) }
    var editedBrightness by remember { mutableFloatStateOf(DefaultStates.brightness) }
    var editedAcTemperature by remember { mutableIntStateOf(DefaultStates.acTemperature) }
    var editedCurtainState by remember { mutableIntStateOf(DefaultStates.curtainState) }
    var editedPurifierLevel by remember { mutableIntStateOf(DefaultStates.purifierLevel) }

    val activeStates = deviceStates

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        LivingRoomColors.BackgroundTop,
                        LivingRoomColors.BackgroundBottom
                    )
                )
            ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 22.dp,
            bottom = 120.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            HomeHeader()
        }

        item {
            EnvironmentOverviewCard()
        }

        item {
            SectionTitle(
                title = "一键场景",
                subtitle = "选择场景，设备状态自动联动",
                action = {
                    SceneStatusPill(
                        text = "${Scenes[selectedSceneIndex].name}模式",
                        icon = Icons.Outlined.AutoAwesome
                    )
                }
            )
        }

        item {
            SceneSelector(
                selectedIndex = selectedSceneIndex,
                onSelected = { index ->
                    selectedSceneIndex = index
                    val states = Scenes[index].deviceStates
                    deviceStates = states
                    editedBrightness = states.brightness
                    editedAcTemperature = states.acTemperature
                    editedCurtainState = states.curtainState
                    editedPurifierLevel = states.purifierLevel
                    isGlobalOn = true
                }
            )
        }

        item {
            SectionTitle(
                title = "核心设备",
                subtitle = "实时控制客厅中的智能设备",
                action = {
                    Text(
                        text = "${if (showAllDevices) "收起" else "管理"}",
                        color = LivingRoomColors.Primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable {
                            showAllDevices = !showAllDevices
                        }
                    )
                }
            )
        }

        item {
            DeviceGrid(
                states = activeStates,
                isGlobalOn = isGlobalOn,
                onToggleGlobal = {
                    isGlobalOn = !isGlobalOn
                },
                onToggleLight = {
                    deviceStates = deviceStates.copy(lightOn = !deviceStates.lightOn)
                },
                onBrightnessChange = { value ->
                    editedBrightness = value
                    deviceStates = deviceStates.copy(
                        lightOn = value > 0f,
                        brightness = value
                    )
                },
                onToggleAc = {
                    deviceStates = deviceStates.copy(acOn = !deviceStates.acOn)
                },
                onTemperatureChange = { delta ->
                    editedAcTemperature = (editedAcTemperature + delta).coerceIn(16, 30)
                    deviceStates = deviceStates.copy(
                        acTemperature = editedAcTemperature,
                        acOn = true
                    )
                },
                onCurtainChange = { newState ->
                    editedCurtainState = newState
                    deviceStates = deviceStates.copy(curtainState = newState)
                },
                onTogglePurifier = {
                    deviceStates = deviceStates.copy(
                        purifierOn = !deviceStates.purifierOn
                    )
                },
                onPurifierLevelChange = { level ->
                    editedPurifierLevel = level
                    deviceStates = deviceStates.copy(
                        purifierOn = true,
                        purifierLevel = level
                    )
                }
            )
        }

        item {
            AnimatedVisibility(
                visible = showAllDevices,
                enter = fadeIn(tween(220)) + expandVertically(tween(260)),
                exit = fadeOut(tween(180)) + shrinkVertically(tween(220))
            ) {
                ExtraDevicePanel()
            }
        }
    }

    BottomControlBar(
        isGlobalOn = isGlobalOn,
        onToggleGlobal = {
            isGlobalOn = !isGlobalOn
        },
        onReset = {
            selectedSceneIndex = 0
            deviceStates = DefaultStates
            editedBrightness = DefaultStates.brightness
            editedAcTemperature = DefaultStates.acTemperature
            editedCurtainState = DefaultStates.curtainState
            editedPurifierLevel = DefaultStates.purifierLevel
            isGlobalOn = true
        }
    )
}

@Composable
private fun HomeHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "客厅",
                style = MaterialTheme.typography.headlineLarge,
                color = LivingRoomColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(LivingRoomColors.Primary)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "所有设备运行正常",
                    color = LivingRoomColors.TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(LivingRoomColors.SurfaceElevated)
                .border(
                    width = 1.dp,
                    color = LivingRoomColors.Border,
                    shape = RoundedCornerShape(15.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.DeviceHub,
                contentDescription = "设备中心",
                tint = LivingRoomColors.Primary,
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
private fun EnvironmentOverviewCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LivingRoomColors.PrimaryGlow,
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.83f, size.height * 0.12f),
                        radius = size.minDimension * 0.72f
                    ),
                    radius = size.minDimension * 0.72f,
                    center = Offset(size.width * 0.83f, size.height * 0.12f)
                )
            },
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = LivingRoomColors.Surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            LivingRoomColors.Border
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Thermostat,
                            contentDescription = null,
                            tint = LivingRoomColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = "当前环境",
                            color = LivingRoomColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(9.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "24",
                            color = LivingRoomColors.TextPrimary,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-1.5).sp
                        )
                        Text(
                            text = "°C",
                            color = LivingRoomColors.TextSecondary,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "PM2.5",
                        color = LivingRoomColors.TextMuted,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(LivingRoomColors.Primary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "优",
                            color = LivingRoomColors.Primary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "12 μg/m³",
                        color = LivingRoomColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(LivingRoomColors.Border)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricItem(
                    label = "相对湿度",
                    value = "52%",
                    icon = Icons.Outlined.Air
                )
                MetricItem(
                    label = "在线设备",
                    value = "8 / 8",
                    icon = Icons.Outlined.DeviceHub
                )
                MetricItem(
                    label = "能耗指数",
                    value = "低",
                    icon = Icons.Outlined.Bolt
                )
            }
        }
    }
}

@Composable
private fun MetricItem(
    label: String,
    value: String,
    icon: ImageVector
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(LivingRoomColors.SurfaceMuted),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = LivingRoomColors.Primary,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                color = LivingRoomColors.TextMuted,
                fontSize = 10.sp
            )
            Text(
                text = value,
                color = LivingRoomColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String,
    action: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Text(
                text = title,
                color = LivingRoomColors.TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = LivingRoomColors.TextMuted,
                fontSize = 12.sp
            )
        }
        action?.invoke()
    }
}

@Composable
private fun SceneStatusPill(
    text: String,
    icon: ImageVector
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(LivingRoomColors.Primary.copy(alpha = 0.10f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = LivingRoomColors.Primary,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            color = LivingRoomColors.Primary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SceneSelector(
    selectedIndex: Int,
    onSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Scenes.forEachIndexed { index, scene ->
            val isSelected = selectedIndex == index
            val backgroundColor by animateColorAsState(
                targetValue = if (isSelected) {
                    LivingRoomColors.Primary
                } else {
                    LivingRoomColors.Surface
                },
                animationSpec = tween(220),
                label = "sceneBackground"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) {
                    Color(0xFF0D2821)
                } else {
                    LivingRoomColors.TextSecondary
                },
                animationSpec = tween(220),
                label = "sceneContent"
            )
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.96f else 1f,
                animationSpec = spring(dampingRatio = 0.55f),
                label = "sceneScale"
            )

            Column(
                modifier = Modifier
                    .width(96.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(20.dp))
                    .background(backgroundColor)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) {
                            Color.Transparent
                        } else {
                            LivingRoomColors.Border
                        },
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        onSelected(index)
                    }
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) {
                                Color.White.copy(alpha = 0.28f)
                            } else {
                                LivingRoomColors.SurfaceMuted
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = scene.icon,
                        contentDescription = scene.name,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(9.dp))
                Text(
                    text = scene.name,
                    color = contentColor,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
                Text(
                    text = scene.subtitle,
                    color = if (isSelected) {
                        Color(0xFF174C3E)
                    } else {
                        LivingRoomColors.TextMuted
                    },
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DeviceGrid(
    states: DeviceStates,
    isGlobalOn: Boolean,
    onToggleGlobal: () -> Unit,
    onToggleLight: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onToggleAc: () -> Unit,
    onTemperatureChange: (Int) -> Unit,
    onCurtainChange: (Int) -> Unit,
    onTogglePurifier: () -> Unit,
    onPurifierLevelChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LightDeviceCard(
                modifier = Modifier.weight(1f),
                isOn = states.lightOn,
                brightness = states.brightness,
                isGlobalOn = isGlobalOn,
                onToggle = onToggleLight,
                onBrightnessChange = onBrightnessChange
            )
            AcDeviceCard(
                modifier = Modifier.weight(1f),
                isOn = states.acOn,
                temperature = states.acTemperature,
                isGlobalOn = isGlobalOn,
                onToggle = onToggleAc,
                onTemperatureChange = onTemperatureChange
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CurtainDeviceCard(
                modifier = Modifier.weight(1f),
                state = states.curtainState,
                isGlobalOn = isGlobalOn,
                onStateChange = onCurtainChange
            )
            PurifierDeviceCard(
                modifier = Modifier.weight(1f),
                isOn = states.purifierOn,
                level = states.purifierLevel,
                isGlobalOn = isGlobalOn,
                onToggle = onTogglePurifier,
                onLevelChange = onPurifierLevelChange
            )
        }
    }
}

@Composable
private fun DeviceCardShell(
    modifier: Modifier,
    isActive: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardColor by animateColorAsState(
        targetValue = if (isActive) {
            LivingRoomColors.Surface
        } else {
            LivingRoomColors.Surface.copy(alpha = 0.72f)
        },
        animationSpec = tween(220),
        label = "deviceCardColor"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) {
            LivingRoomColors.Primary.copy(alpha = 0.20f)
        } else {
            LivingRoomColors.Border
        },
        animationSpec = tween(220),
        label = "deviceCardBorder"
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .animateContentSize(
                    animationSpec = tween(240)
                ),
            content = content
        )
    }
}

@Composable
private fun DeviceHeader(
    icon: ImageVector,
    title: String,
    isOn: Boolean,
    isGlobalOn: Boolean,
    iconColor: Color,
    onToggle: () -> Unit
) {
    val effectiveOn = isOn && isGlobalOn
    val iconBackground by animateColorAsState(
        targetValue = if (effectiveOn) {
            iconColor.copy(alpha = 0.16f)
        } else {
            LivingRoomColors.SurfaceMuted
        },
        animationSpec = tween(220),
        label = "deviceIconBackground"
    )
    val iconTint by animateColorAsState(
        targetValue = if (effectiveOn) iconColor else LivingRoomColors.TextMuted,
        animationSpec = tween(220),
        label = "deviceIconTint"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                color = LivingRoomColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        ToggleSwitch(
            checked = effectiveOn,
            onCheckedChange = { onToggle() }
        )
    }
}

@Composable
private fun ToggleSwitch(
    checked: Boolean,
    onCheckedChange: () -> Unit
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) {
            LivingRoomColors.Primary
        } else {
            LivingRoomColors.SurfaceMuted
        },
        animationSpec = tween(180),
        label = "toggleTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.65f),
        label = "toggleThumb"
    )

    Box(
        modifier = Modifier
            .width(42.dp)
            .height(24.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable { onCheckedChange() },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(20.dp)
                .clip(CircleShape)
                .background(if (checked) Color(0xFF073D30) else LivingRoomColors.TextSecondary)
        )
    }
}

@Composable
private fun LightDeviceCard(
    modifier: Modifier,
    isOn: Boolean,
    brightness: Float,
    isGlobalOn: Boolean,
    onToggle: () -> Unit,
    onBrightnessChange: (Float) -> Unit
) {
    val effectiveOn = isOn && isGlobalOn
    val percentage = (brightness * 100).roundToInt()

    DeviceCardShell(
        modifier = modifier,
        isActive = effectiveOn
    ) {
        DeviceHeader(
            icon = Icons.Outlined.LightMode,
            title = "主灯",
            isOn = isOn,
            isGlobalOn = isGlobalOn,
            iconColor = LivingRoomColors.Warning,
            onToggle = onToggle
        )
        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "亮度",
                color = LivingRoomColors.TextMuted,
                fontSize = 11.sp
            )
            Text(
                text = "$percentage%",
                color = if (effectiveOn) {
                    LivingRoomColors.Warning
                } else {
                    LivingRoomColors.TextMuted
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = brightness,
            onValueChange = onBrightnessChange,
            enabled = isGlobalOn,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = LivingRoomColors.Warning,
                activeTrackColor = LivingRoomColors.Warning,
                inactiveTrackColor = LivingRoomColors.SurfaceMuted,
                disabledThumbColor = LivingRoomColors.TextMuted,
                disabledActiveTrackColor = LivingRoomColors.TextMuted,
                disabledInactiveTrackColor = LivingRoomColors.SurfaceMuted
            )
        )
        Text(
            text = if (effectiveOn) "柔和暖光 · 已连接" else "灯光已关闭",
            color = LivingRoomColors.TextMuted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun AcDeviceCard(
    modifier: Modifier,
    isOn: Boolean,
    temperature: Int,
    isGlobalOn: Boolean,
    onToggle: () -> Unit,
    onTemperatureChange: (Int) -> Unit
) {
    val effectiveOn = isOn && isGlobalOn

    DeviceCardShell(
        modifier = modifier,
        isActive = effectiveOn
    ) {
        DeviceHeader(
            icon = Icons.Outlined.Thermostat,
            title = "空调",
            isOn = isOn,
            isGlobalOn = isGlobalOn,
            iconColor = LivingRoomColors.Secondary,
            onToggle = onToggle
        )
        Spacer(modifier = Modifier.height(17.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TemperatureButton(
                icon = Icons.Outlined.ChevronLeft,
                enabled = isGlobalOn,
                onClick = { onTemperatureChange(-1) }
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = "$temperature",
                        color = if (effectiveOn) {
                            LivingRoomColors.TextPrimary
                        } else {
                            LivingRoomColors.TextMuted
                        },
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Light
                    )
                    Text(
                        text = "°C",
                        color = LivingRoomColors.TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
                Text(
                    text = if (effectiveOn) "制冷模式" else "已关闭",
                    color = LivingRoomColors.TextMuted,
                    fontSize = 10.sp
                )
            }
            TemperatureButton(
                icon = Icons.Outlined.ChevronRight,
                enabled = isGlobalOn,
                onClick = { onTemperatureChange(1) }
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "目标温度 16–30°C",
            color = LivingRoomColors.TextMuted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun TemperatureButton(
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.55f),
        label = "temperatureButtonScale"
    )
    Box(
        modifier = Modifier
            .size(32.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(LivingRoomColors.SurfaceMuted)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) {
                LivingRoomColors.TextPrimary
            } else {
                LivingRoomColors.TextMuted
            },
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CurtainDeviceCard(
    modifier: Modifier,
    state: Int,
    isGlobalOn: Boolean,
    onStateChange: (Int) -> Unit
) {
    val stateNames = listOf("已打开", "半开", "已闭合")
    val effectiveState = if (isGlobalOn) state else 0

    DeviceCardShell(
        modifier = modifier,
        isActive = isGlobalOn
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            LivingRoomColors.WindowBlue.copy(
                                alpha = if (isGlobalOn) 0.16f else 0.08f
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Window,
                        contentDescription = "电动窗帘",
                        tint = if (isGlobalOn) {
                            LivingRoomColors.WindowBlue
                        } else {
                            LivingRoomColors.TextMuted
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "电动窗帘",
                    color = LivingRoomColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Icon(
                imageVector = if (effectiveState == 2) {
                    Icons.Outlined.DarkMode
                } else {
                    Icons.Outlined.LightMode
                },
                contentDescription = null,
                tint = LivingRoomColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(17.dp))

        Text(
            text = stateNames[effectiveState],
            color = LivingRoomColors.TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "开合度 ${100 - effectiveState * 50}%",
            color = LivingRoomColors.TextMuted,
            fontSize = 10.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        CurtainProgress(state = effectiveState)

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CurtainActionButton(
                text = "打开",
                selected = effectiveState == 0,
                enabled = isGlobalOn,
                modifier = Modifier.weight(1f)
            ) {
                onStateChange(0)
            }
            CurtainActionButton(
                text = "暂停",
                selected = effectiveState == 1,
                enabled = isGlobalOn,
                modifier = Modifier.weight(1f)
            ) {
                onStateChange(1)
            }
            CurtainActionButton(
                text = "闭合",
                selected = effectiveState == 2,
                enabled = isGlobalOn,
                modifier = Modifier.weight(1f)
            ) {
                onStateChange(2)
            }
        }
    }
}

@Composable
private fun CurtainProgress(state: Int) {
    val progress by animateFloatAsState(
        targetValue = (100 - state * 50) / 