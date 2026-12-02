设计采用偏暖的深墨绿色作为主色，搭配柔和米白背景与低饱和状态色，营造安静、可靠且具有家居质感的控制中心。页面通过环境概览、场景模式、设备网格和底部总控形成清晰的信息层级，设备卡片统一使用 24dp 圆角与细腻的状态动效。四种场景会联动灯光亮度、空调温度、窗帘位置和净化器档位，所有核心控件均具备真实状态响应。底部总开关保持常驻，方便用户随时执行全屋开启或关闭操作。

```kotlin
package com.example.smarthomelivingroom

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val ForestGreen = Color(0xFF214E43)
private val DeepForest = Color(0xFF163A32)
private val SageGreen = Color(0xFF7AA796)
private val MintSurface = Color(0xFFE7F1EC)
private val WarmIvory = Color(0xFFF7F5EF)
private val PureWhite = Color(0xFFFFFFFF)
private val InkBlack = Color(0xFF17201D)
private val SecondaryText = Color(0xFF68736F)
private val OutlineSoft = Color(0xFFDCE4DF)
private val WarmYellow = Color(0xFFF2C76E)
private val WarmYellowSurface = Color(0xFFFFF3D6)
private val SkyBlue = Color(0xFF78AFC7)
private val SkyBlueSurface = Color(0xFFE8F4F8)
private val SoftRed = Color(0xFFCF6C63)
private val DisabledSurface = Color(0xFFF0F1ED)

private val PageHorizontalPadding = 20.dp
private val SectionSpacing = 24.dp
private val CardCornerRadius = 24.dp

private enum class CurtainState(val label: String, val symbol: String) {
    OPEN("打开", "↔"),
    PAUSED("暂停", "Ⅱ"),
    CLOSED("合上", "↕")
}

@Immutable
private data class ScenePreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val symbol: String,
    val lightOn: Boolean,
    val brightness: Float,
    val airConditionerOn: Boolean,
    val targetTemperature: Int,
    val curtainState: CurtainState,
    val purifierOn: Boolean,
    val purifierLevel: Int
)

private val scenePresets = listOf(
    ScenePreset(
        id = "home",
        name = "回家",
        subtitle = "明亮舒适",
        symbol = "⌂",
        lightOn = true,
        brightness = 72f,
        airConditionerOn = true,
        targetTemperature = 24,
        curtainState = CurtainState.OPEN,
        purifierOn = true,
        purifierLevel = 2
    ),
    ScenePreset(
        id = "movie",
        name = "观影",
        subtitle = "沉浸氛围",
        symbol = "▶",
        lightOn = true,
        brightness = 24f,
        airConditionerOn = true,
        targetTemperature = 23,
        curtainState = CurtainState.CLOSED,
        purifierOn = true,
        purifierLevel = 1
    ),
    ScenePreset(
        id = "guest",
        name = "会客",
        subtitle = "清新明亮",
        symbol = "●",
        lightOn = true,
        brightness = 88f,
        airConditionerOn = true,
        targetTemperature = 24,
        curtainState = CurtainState.OPEN,
        purifierOn = true,
        purifierLevel = 3
    ),
    ScenePreset(
        id = "sleep",
        name = "睡眠",
        subtitle = "安静节能",
        symbol = "☾",
        lightOn = false,
        brightness = 12f,
        airConditionerOn = true,
        targetTemperature = 26,
        curtainState = CurtainState.CLOSED,
        purifierOn = true,
        purifierLevel = 1
    )
)

@Composable
fun LivingRoomControlCenter() {
    var selectedSceneId by remember { mutableStateOf(scenePresets.first().id) }

    var lightOn by remember { mutableStateOf(scenePresets.first().lightOn) }
    var lightBrightness by remember { mutableStateOf(scenePresets.first().brightness) }

    var airConditionerOn by remember {
        mutableStateOf(scenePresets.first().airConditionerOn)
    }
    var targetTemperature by remember {
        mutableStateOf(scenePresets.first().targetTemperature)
    }

    var curtainState by remember {
        mutableStateOf(scenePresets.first().curtainState)
    }

    var purifierOn by remember {
        mutableStateOf(scenePresets.first().purifierOn)
    }
    var purifierLevel by remember {
        mutableStateOf(scenePresets.first().purifierLevel)
    }

    val activeDeviceCount = listOf(
        lightOn,
        airConditionerOn,
        purifierOn
    ).count { it } + 1

    val allPoweredOn = lightOn && airConditionerOn && purifierOn

    fun applyScene(scene: ScenePreset) {
        selectedSceneId = scene.id
        lightOn = scene.lightOn
        lightBrightness = scene.brightness
        airConditionerOn = scene.airConditionerOn
        targetTemperature = scene.targetTemperature
        curtainState = scene.curtainState
        purifierOn = scene.purifierOn
        purifierLevel = scene.purifierLevel
    }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = ForestGreen,
            onPrimary = PureWhite,
            secondary = SageGreen,
            background = WarmIvory,
            surface = PureWhite,
            onSurface = InkBlack,
            outline = OutlineSoft
        ),
        typography = MaterialTheme.typography.copy(
            headlineLarge = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            ),
            titleLarge = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            titleMedium = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold
            ),
            bodyMedium = MaterialTheme.typography.bodyMedium.copy(
                lineHeight = 20.sp
            )
        )
    ) {
        Scaffold(
            containerColor = WarmIvory,
            bottomBar = {
                GlobalControlBar(
                    allPoweredOn = allPoweredOn,
                    activeDeviceCount = activeDeviceCount,
                    onToggleAll = {
                        val newPowerState = !allPoweredOn
                        lightOn = newPowerState
                        airConditionerOn = newPowerState
                        purifierOn = newPowerState

                        if (newPowerState) {
                            lightBrightness = 70f
                            targetTemperature = 24
                            purifierLevel = 2
                        }

                        selectedSceneId = ""
                    }
                )
            }
        ) { scaffoldPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(scaffoldPadding),
                contentPadding = PaddingValues(
                    start = PageHorizontalPadding,
                    top = WindowInsets.statusBars
                        .asPaddingValues()
                        .calculateTopPadding() + 16.dp,
                    end = PageHorizontalPadding,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(SectionSpacing)
            ) {
                item {
                    PageHeader()
                }

                item {
                    EnvironmentOverview(
                        activeDeviceCount = activeDeviceCount
                    )
                }

                item {
                    SectionHeader(
                        title = "快捷场景",
                        subtitle = "选择场景，设备将自动调整"
                    )
                }

                item {
                    SceneSelector(
                        scenes = scenePresets,
                        selectedSceneId = selectedSceneId,
                        onSceneSelected = ::applyScene
                    )
                }

                item {
                    SectionHeader(
                        title = "客厅设备",
                        subtitle = "$activeDeviceCount 台设备正在运行"
                    )
                }

                item {
                    DeviceGrid(
                        lightOn = lightOn,
                        brightness = lightBrightness,
                        onLightPowerChanged = {
                            lightOn = it
                            selectedSceneId = ""
                        },
                        onBrightnessChanged = {
                            lightBrightness = it
                            if (!lightOn && it > 0f) {
                                lightOn = true
                            }
                            selectedSceneId = ""
                        },
                        airConditionerOn = airConditionerOn,
                        targetTemperature = targetTemperature,
                        onAirConditionerPowerChanged = {
                            airConditionerOn = it
                            selectedSceneId = ""
                        },
                        onTemperatureChanged = {
                            targetTemperature = it.coerceIn(18, 30)
                            selectedSceneId = ""
                        },
                        curtainState = curtainState,
                        onCurtainStateChanged = {
                            curtainState = it
                            selectedSceneId = ""
                        },
                        purifierOn = purifierOn,
                        purifierLevel = purifierLevel,
                        onPurifierPowerChanged = {
                            purifierOn = it
                            selectedSceneId = ""
                        },
                        onPurifierLevelChanged = {
                            purifierLevel = it.coerceIn(1, 3)
                            if (!purifierOn) {
                                purifierOn = true
                            }
                            selectedSceneId = ""
                        }
                    )
                }

                item {
                    HomeTipCard()
                }
            }
        }
    }
}

@Composable
private fun PageHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "下午好",
                color = SecondaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "客厅",
                color = InkBlack,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            )
        }

        Surface(
            modifier = Modifier
                .size(48.dp)
                .semantics {
                    contentDescription = "家庭设置"
                    role = Role.Button
                }
                .clickable { },
            shape = CircleShape,
            color = PureWhite,
            shadowElevation = 2.dp
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⌘",
                    color = ForestGreen,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun EnvironmentOverview(
    activeDeviceCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = DeepForest
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "客厅环境",
                        color = PureWhite.copy(alpha = 0.72f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "24°C",
                        color = PureWhite,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-1.2).sp
                    )
                    Text(
                        text = "体感舒适",
                        color = PureWhite.copy(alpha = 0.78f),
                        fontSize = 13.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PureWhite.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 13.dp,
                            vertical = 9.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    color = Color(0xFF8FE0B5),
                                    shape = CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "$activeDeviceCount / 4 在线",
                            color = PureWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EnvironmentMetric(
                    modifier = Modifier.weight(1f),
                    symbol = "◌",
                    value = "52%",
                    label = "相对湿度"
                )
                EnvironmentMetric(
                    modifier = Modifier.weight(1f),
                    symbol = "✦",
                    value = "优",
                    label = "PM2.5 · 12"
                )
                EnvironmentMetric(
                    modifier = Modifier.weight(1f),
                    symbol = "↗",
                    value = "静音",
                    label = "当前状态"
                )
            }
        }
    }
}

@Composable
private fun EnvironmentMetric(
    modifier: Modifier = Modifier,
    symbol: String,
    value: String,
    label: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = PureWhite.copy(alpha = 0.09f)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 13.dp
            )
        ) {
            Text(
                text = symbol,
                color = Color(0xFFB9E0D1),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                color = PureWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = PureWhite.copy(alpha = 0.62f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = title,
            color = InkBlack,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = subtitle,
            color = SecondaryText,
            fontSize = 12.sp,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun SceneSelector(
    scenes: List<ScenePreset>,
    selectedSceneId: String,
    onSceneSelected: (ScenePreset) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(end = 8.dp)
    ) {
        items(
            items = scenes,
            key = { it.id }
        ) { scene ->
            val selected = scene.id == selectedSceneId
            val backgroundColor by animateColorAsState(
                targetValue = if (selected) ForestGreen else PureWhite,
                animationSpec = tween(260),
                label = "sceneBackground"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) PureWhite else InkBlack,
                animationSpec = tween(260),
                label = "sceneContent"
            )

            Surface(
                modifier = Modifier
                    .animateContentSize()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable {
                        onSceneSelected(scene)
                    },
                shape = RoundedCornerShape(22.dp),
                color = backgroundColor,
                shadowElevation = if (selected) 4.dp else 1.dp,
                border = if (selected) {
                    null
                } else {
                    androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = OutlineSoft
                    )
                }
            ) {
                Row(
                    modifier = Modifier.padding(
                        start = 14.dp,
                        top = 13.dp,
                        end = if (selected) 18.dp else 14.dp,
                        bottom = 13.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = CircleShape,
                        color = if (selected) {
                            PureWhite.copy(alpha = 0.14f)
                        } else {
                            MintSurface
                        }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = scene.symbol,
                                color = if (selected) PureWhite else ForestGreen,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.size(10.dp))

                    Column {
                        Text(
                            text = scene.name,
                            color = contentColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        AnimatedVisibility(visible = selected) {
                            Text(
                                text = scene.subtitle,
                                color = PureWhite.copy(alpha = 0.68f),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceGrid(
    lightOn: Boolean,
    brightness: Float,
    onLightPowerChanged: (Boolean) -> Unit,
    onBrightnessChanged: (Float) -> Unit,
    airConditionerOn: Boolean,
    targetTemperature: Int,
    onAirConditionerPowerChanged: (Boolean) -> Unit,
    onTemperatureChanged: (Int) -> Unit,
    curtainState: CurtainState,
    onCurtainStateChanged: (CurtainState) -> Unit,
    purifierOn: Boolean,
    purifierLevel: Int,
    onPurifierPowerChanged: (Boolean) -> Unit,
    onPurifierLevelChanged: (Int) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LightControlCard(
                modifier = Modifier.weight(1f),
                isOn = lightOn,
                brightness = brightness,
                onPowerChanged = onLightPowerChanged,
                onBrightnessChanged = onBrightnessChanged
            )

            AirConditionerCard(
                modifier = Modifier.weight(1f),
                isOn = airConditionerOn,
                temperature = targetTemperature,
                onPowerChanged = onAirConditionerPowerChanged,
                onTemperatureChanged = onTemperatureChanged
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CurtainControlCard(
                modifier = Modifier.weight(1f),
                state = curtainState,
                onStateChanged = onCurtainStateChanged
            )

            PurifierControlCard(
                modifier = Modifier.weight(1f),
                isOn = purifierOn,
                level = purifierLevel,
                onPowerChanged = onPurifierPowerChanged,
                onLevelChanged = onPurifierLevelChanged
            )
        }
    }
}

@Composable
private fun DeviceCardContainer(
    modifier: Modifier = Modifier,
    active: Boolean,
    activeColor: Color = MintSurface,
    content: @Composable () -> Unit
) {
    val cardColor by animateColorAsState(
        targetValue = if (active) activeColor else PureWhite,
        animationSpec = tween(300),
        label = "deviceCardColor"
    )

    Card(
        modifier = modifier.height(252.dp),
        shape = RoundedCornerShape(CardCornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (active) 2.dp else 1.dp
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (active) {
                ForestGreen.copy(alpha = 0.12f)
            } else {
                OutlineSoft
            }
        )
    ) {
        content()
    }
}

@Composable
private fun DeviceHeader(
    symbol: String,
    title: String,
    status: String,
    isOn: Boolean,
    onPowerChanged: ((Boolean) -> Unit)? = null,
    accentColor: Color = ForestGreen
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(42.dp),
            shape = RoundedCornerShape(14.dp),
            color = if (isOn) {
                accentColor
            } else {
                DisabledSurface
            }
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = symbol,
                    color = if (isOn) PureWhite else SecondaryText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (onPowerChanged != null) {
            Switch(
                checked = isOn,
                onCheckedChange = onPowerChanged,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = accentColor,
                    uncheckedThumbColor = PureWhite,
                    uncheckedTrackColor = Color(0xFFC8CECB),
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text(
        text = title,
        color = InkBlack,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
    Spacer(modifier = Modifier.height(3.dp))
    Text(
        text = status,
        color = if (isOn) ForestGreen else SecondaryText,
        fontSize = 11.sp,
        fontWeight = if (isOn) FontWeight.SemiBold else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun LightControlCard(
    modifier: Modifier = Modifier,
    isOn: Boolean,
    brightness: Float,
    onPowerChanged: (Boolean) -> Unit,
    onBrightnessChanged: (Float) -> Unit
) {
    val animatedBrightness by animateFloatAsState(
        targetValue = brightness,
        animationSpec = tween(180),
        label = "lightBrightness"
    )

    DeviceCardContainer(
        modifier = modifier,
        active = isOn,
        activeColor = WarmYellowSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(17.dp)
        ) {
            DeviceHeader(
                symbol = "✦",
                title = "主灯",
                status = if (isOn) {
                    "已开启 · ${animatedBrightness.roundToInt()}%"
                } else {
                    "已关闭"
                },
                isOn = isOn,
                onPowerChanged = onPowerChanged,
                accentColor = Color(0xFFB78327)
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "亮度",
                    color = SecondaryText,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${brightness.roundToInt()}%",
                    color = InkBlack,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Slider(
                value = brightness,
                onValueChange = onBrightnessChanged,
                valueRange = 0f..100f,
                enabled = isOn,
                colors = SliderDefaults.colors(
                    thumbColor = WarmYellow,
                    activeTrackColor = WarmYellow,
                    inactiveTrackColor = WarmYellow.copy(alpha = 0.22f),
                    disabledThumbColor = SecondaryText.copy(alpha = 0.45f),
                    disabledActiveTrackColor = SecondaryText.copy(alpha = 0.2f),
                    disabledInactiveTrackColor = SecondaryText.copy(alpha = 0.12f)
                )
            )
        }
    }
}

@Composable
private fun AirConditionerCard(
    modifier: Modifier = Modifier,
    isOn: Boolean,
    temperature: Int,
    onPowerChanged: (Boolean) -> Unit,
    onTemperatureChanged: (Int) -> Unit
) {
    DeviceCardContainer(
        modifier = modifier,
        active = isOn,
        activeColor = SkyBlueSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(17.dp)
        ) {
            DeviceHeader(
                symbol = "❄",
                title = "空调",
                status = if (isOn) "制冷 · 自动风" else "已关闭",
                isOn = isOn,
                onPowerChanged = onPowerChanged,
                accentColor = Color(0xFF4F8EA8)
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "目标温度",
                color = SecondaryText,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RoundControlButton(
                    text = "−",
                    contentDescription = "降低空调温度",
                    enabled = isOn && temperature > 18,
                    onClick = {
                        onTemperatureChanged(temperature - 1)
                    }
                )

                Text(
                    text = "$temperature°",
                    color = if (isOn) InkBlack else SecondaryText,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )

                RoundControlButton(
                    text = "+",
                    contentDescription = "提高空调温度",
                    enabled = isOn && temperature < 30,
                    onClick = {
                        onTemperatureChanged(temperature + 1)
                    }
                )
            }
        }
    }
}

@Composable
private fun CurtainControlCard(
    modifier: Modifier = Modifier,
    state: CurtainState,
    onStateChanged: (CurtainState) -> Unit
) {
    val isActive = state != CurtainState.CLOSED

    DeviceCardContainer(
        modifier = modifier,
        active = isActive,
        activeColor = MintSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(17.dp)
        ) {
            DeviceHeader(
                symbol = "▥",
                title = "电动窗帘",
                status = when (state) {
                    CurtainState.OPEN -> "已完全打开"
                    CurtainState.PAUSED -> "已暂停移动"
                    CurtainState.CLOSED -> "已完全合上"
                },
                isOn = isActive,
                accentColor = ForestGreen
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "窗帘控制",
                color = SecondaryText,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CurtainState.entries.forEach { option ->
                    val selected = option == state
                    val optionColor by animateColorAsState(
                        targetValue = if (selected) ForestGreen else PureWhite,
                        animationSpec = tween(200),
                        label = "curtainOption"
                    )

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onStateChanged(option)
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = optionColor,
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = if (selected) ForestGreen else OutlineSoft
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 8.dp
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = option.symbol,
                                color = if (selected) PureWhite else SecondaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = option.label,
                                color = if (selected) PureWhite else InkBlack,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PurifierControlCard(
    modifier: Modifier = Modifier,
    isOn: Boolean,
    level: Int,
    onPowerChanged: (Boolean) -> Unit,
    onLevelChanged: (Int) -> Unit
) {
    DeviceCardContainer(
        modifier = modifier,
        active = isOn,
        activeColor = MintSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(17.dp)
        ) {
            DeviceHeader(
                symbol = "◎",
                title = "空气净化器",
                status = if (isOn) {
                    "$level 档 · PM2.5 优"
                } else {
                    "已关闭"
                },
                isOn = isOn,
                onPowerChanged = onPowerChanged,
                accentColor = SageGreen
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "运行档位",
                color = SecondaryText,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                (1..3).forEach { option ->
                    LevelButton(
                        modifier = Modifier.weight(1f),
                        level = option,
                        selected = isOn && level == option,
                        onClick = {
                            onLevelChanged(option)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelButton(
    modifier: Modifier = Modifier,
    level: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) ForestGreen else PureWhite,
        animationSpec = tween(200),
        label = "levelBackground"
    )

    Surface(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (selected) ForestGreen else OutlineSoft
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = level.toString(),
                color = if (selected) PureWhite else InkBlack,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = when (level) {
                    1 -> "静音"
                    2 -> "自动"
                    else -> "强劲"
                },
                color = if (selected) {
                    PureWhite.copy(alpha = 0.72f)
                } else {
                    SecondaryText
                },
                fontSize = 8.sp
            )
        }
    }
}

@Composable
private fun RoundControlButton(
    text: String,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(38.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Button
            }
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = remember {
                    MutableInteractionSource()
                },
                indication = null,
                onClick = onClick
            ),
        shape = CircleShape,
        color = PureWhite,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = OutlineSoft
        )
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = InkBlack,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun HomeTipCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = OutlineSoft
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = WarmYellowSurface
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✦",
                        color = Color(0xFFB78327),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.size(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "节能建议",
                    color = InkBlack,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "当前空气质量良好，可将净化器切换至静音档。",
                    color = SecondaryText,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun GlobalControlBar(
    allPoweredOn: Boolean,
    activeDeviceCount: Int,
    onToggleAll: () -> Unit
) {
    Surface(
        color = PureWhite,
        shadowElevation = 14.dp
    ) {
        Column {
            Divider(
                color = OutlineSoft,
                thickness = 1.dp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = PageHorizontalPadding,
                        top = 14.dp,
                        end = PageHorizontalPadding,
                        bottom = WindowInsets.navigationBars
                            .asPaddingValues()
                            .calculateBottomPadding() + 14.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(15.dp),
                    color = if (allPoweredOn) MintSurface else DisabledSurface
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⌁",
                            color = if (allPoweredOn) ForestGreen else SecondaryText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.size(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (allPoweredOn) "客厅设备已开启" else "客厅快捷总控",
                        color = InkBlack,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$activeDeviceCount 台设备正在运行",
                        color = SecondaryText,
                        fontSize = 11.sp
                    )
                }

                Button(
                    onClick = onToggleAll,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (allPoweredOn) SoftRed else ForestGreen,
                        contentColor = PureWhite
                    ),
                    contentPadding = PaddingValues(
                        horizontal = 18.dp,
                        vertical = 12.dp
                    )
                ) {
                    Text(
                        text = if (allPoweredOn) "全部关闭" else "全部开启",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(
    name = "智能家居客厅控制中心",
    showBackground = true,
    showSystemUi = true,
    backgroundColor = 0xFFF7F5EF
)
@Composable
private fun LivingRoomControlCenterPreview() {
    LivingRoomControlCenter()
}
```