**设计思路**
1. 采用深空灰基底搭配青绿与暖橙双主色，通过径向渐变光晕与微边框构建具有「呼吸感」的深色高级质感。
2. 布局遵循「环境总览 → 场景分发 → 设备精控 → 全局兜底」的信息层级，双列网格配合统一封装的卡片基座保证视觉节奏一致。
3. 状态统一上提（State Hoisting）至单一数据源，场景点击即向下分发预设设备状态，手动微调则自动解绑场景高亮，形成清晰逻辑闭环。
4. 全面运用 `animate*AsState` 与 `Crossfade` 为光晕、背景、控件及内容区提供无跳变的丝滑过渡，底部悬浮栏兼顾层级分离与单手可达性。

---

```kotlin
package com.example.smarthome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateDpAsState
import androidx.compose.animation.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.Dehaze
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.FilterDrama
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------------- 配色规范 ---------------- */
object AppColors {
    val Background = Color(0xFF0B0E14)
    val CardBg = Color(0xFF161B22)
    val CardBgActive = Color(0xFF1C2532)
    val Primary = Color(0xFF5EEAD4)
    val AccentWarm = Color(0xFFFFB86B)
    val Danger = Color(0xFFEF4444)
    val TextMain = Color(0xFFF1F5F9)
    val TextSub = Color(0xFF94A3B8)
    val Divider = Color(0xFF2A313C)
}

/* ---------------- Mock 数据 & 状态模型 ---------------- */
enum class Scene(val label: String, val icon: ImageVector) {
    HOME("回家", Icons.Filled.Home),
    MOVIE("观影", Icons.Filled.Movie),
    GUEST("会客", Icons.Filled.People),
    SLEEP("睡眠", Icons.Filled.Brightness3)
}

enum class CurtainMode { OPEN, CLOSED, PAUSED }

data class HomeUiState(
    val activeScene: Scene? = Scene.HOME,
    val lightOn: Boolean = true,
    val lightBrightness: Float = 0.8f,
    val acOn: Boolean = true,
    val acTemp: Int = 24,
    val curtainMode: CurtainMode = CurtainMode.OPEN,
    val purifierOn: Boolean = false,
    val purifierLevel: Int = 1,
    val onlineDevices: Int = 12
)

/* ---------------- 主页面 ---------------- */
@Composable
fun SmartHomeScreen() {
    var uiState by remember { mutableStateOf(HomeUiState()) }

    fun applyScene(scene: Scene) {
        uiState = when (scene) {
            Scene.HOME -> uiState.copy(
                activeScene = scene, lightOn = true, lightBrightness = 0.8f,
                acOn = true, acTemp = 24, curtainMode = CurtainMode.OPEN,
                purifierOn = false, purifierLevel = 1
            )
            Scene.MOVIE -> uiState.copy(
                activeScene = scene, lightOn = true, lightBrightness = 0.2f,
                acOn = true, acTemp = 25, curtainMode = CurtainMode.CLOSED,
                purifierOn = true, purifierLevel = 1
            )
            Scene.GUEST -> uiState.copy(
                activeScene = scene, lightOn = true, lightBrightness = 1.0f,
                acOn = true, acTemp = 22, curtainMode = CurtainMode.OPEN,
                purifierOn = true, purifierLevel = 2
            )
            Scene.SLEEP -> uiState.copy(
                activeScene = scene, lightOn = false, lightBrightness = 0f,
                acOn = true, acTemp = 26, curtainMode = CurtainMode.CLOSED,
                purifierOn = true, purifierLevel = 1
            )
        }
    }

    fun manualAdjust(block: (HomeUiState) -> HomeUiState) {
        uiState = block(uiState).copy(activeScene = null)
    }

    val allOff = !uiState.lightOn && !uiState.acOn &&
            uiState.curtainMode == CurtainMode.CLOSED && !uiState.purifierOn

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            BottomGlobalControl(
                allOff = allOff,
                onToggle = {
                    if (allOff) {
                        applyScene(Scene.HOME)
                    } else {
                        uiState = uiState.copy(
                            activeScene = null, lightOn = false, lightBrightness = 0f,
                            acOn = false, curtainMode = CurtainMode.CLOSED, purifierOn = false
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(28.dp))
            HeaderGreeting()
            Spacer(Modifier.height(24.dp))
            EnvironmentOverview(uiState.onlineDevices)
            Spacer(Modifier.height(28.dp))
            SectionTitle("快捷场景", "联动切换")
            Spacer(Modifier.height(14.dp))
            SceneSelector(uiState.activeScene) { applyScene(it) }
            Spacer(Modifier.height(28.dp))
            SectionTitle("设备控制", "${uiState.onlineDevices} 台设备")
            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.weight(1f)) {
                    MainLightCard(uiState) { manualAdjust(it) }
                    Spacer(Modifier.height(14.dp))
                    CurtainCard(uiState) { manualAdjust(it) }
                }
                Column(Modifier.weight(1f)) {
                    ACCard(uiState) { manualAdjust(it) }
                    Spacer(Modifier.height(14.dp))
                    PurifierCard(uiState) { manualAdjust(it) }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ---------------- 顶部 & 场景子组件 ---------------- */
@Composable
fun HeaderGreeting() {
    Column {
        Text("晚上好 👋", color = AppColors.TextSub, fontSize = 14.sp)
        Spacer(Modifier.height(4.dp))
        Text("客厅控制中心", color = AppColors.TextMain, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SectionTitle(text: String, trailing: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text, color = AppColors.TextMain, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        Text(trailing, color = AppColors.TextSub, fontSize = 12.sp)
    }
}

@Composable
fun EnvironmentOverview(online: Int) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.CardBg),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(vertical = 20.dp, horizontal = 8.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EnvItem(Icons.Filled.WbSunny, "24°C", "温度", AppColors.AccentWarm)
            EnvDivider()
            EnvItem(Icons.Filled.Opacity, "52%", "湿度", AppColors.Primary)
            EnvDivider()
            EnvItem(Icons.Filled.FilterDrama, "优", "PM2.5", AppColors.Primary)
            EnvDivider()
            EnvItem(Icons.Filled.Devices, "$online", "在线", AppColors.TextMain)
        }
    }
}

@Composable
fun EnvItem(icon: ImageVector, value: String, label: String, tint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(6.dp))
        Text(value, color = AppColors.TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(label, color = AppColors.TextSub, fontSize = 11.sp)
    }
}

@Composable
fun EnvDivider() {
    Box(Modifier.width(1.dp).height(32.dp).background(AppColors.Divider))
}

@Composable
fun SceneSelector(activeScene: Scene?, onSelect: (Scene) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Scene.values().forEach { scene ->
            val selected = activeScene == scene
            val bg by animateColorAsState(if (selected) AppColors.Primary else AppColors.CardBg)
            val content by animateColorAsState(if (selected) AppColors.Background else AppColors.TextSub)
            val elevation by animateDpAsState(if (selected) 8.dp else 0.dp)

            Row(
                modifier = Modifier
                    .weight(1f)
                    .shadow(elevation, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg)
                    .clickable { onSelect(scene) }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(scene.icon, null, tint = content, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(scene.label, color = content, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

/* ---------------- 通用设备卡片基座 ---------------- */
@Composable
fun DeviceCardBase(
    title: String,
    icon: ImageVector,
    isOn: Boolean,
    accentColor: Color,
    showSwitch: Boolean = true,
    onToggle: (Boolean) -> Unit = {},
    content: @Composable () -> Unit
) {
    val bgColor by animateColorAsState(if (isOn) AppColors.CardBgActive else AppColors.CardBg)
    val iconTint by animateColorAsState(if (isOn) accentColor else AppColors.TextSub)
    val glowAlpha by animateFloatAsState(if (isOn) 1f else 0f)
    val borderColor by animateColorAsState(if (isOn) accentColor.copy(alpha = 0.25f) else AppColors.Divider)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 178.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .drawBehind {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.16f * glowAlpha), Color.Transparent),
                        center = Offset(size.width, 0f),
                        radius = size.width * 1.3f
                    ),
                    cornerRadius = CornerRadius(24.dp.toPx())
                )
            }
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(
                title,
                color = AppColors.TextMain,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            if (showSwitch) {
                Switch(
                    checked = isOn,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = AppColors.TextSub,
                        uncheckedTrackColor = AppColors.Divider
                    ),
                    modifier = Modifier.scale(0.75f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            content()
        }
    }
}

/* ---------------- 四个设备卡片 ---------------- */
@Composable
fun MainLightCard(state: HomeUiState, adjust: ((HomeUiState) -> HomeUiState) -> Unit) {
    DeviceCardBase(
        title = "主灯",
        icon = Icons.Filled.WbSunny,
        isOn = state.lightOn,
        accentColor = AppColors.Primary,
        onToggle = { adjust { it.copy(lightOn = it) } }
    ) {
        Crossfade(targetState = state.lightOn) { on ->
            if (on) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("亮度", color = AppColors.TextSub, fontSize = 12.sp)
                        Text(
                            "${(state.lightBrightness * 100).toInt()}%",
                            color = AppColors.Primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Slider(
                        value = state.lightBrightness,
                        onValueChange = { adjust { s -> s.copy(lightBrightness = it) } },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = AppColors.Primary,
                            inactiveTrackColor = AppColors.Divider
                        ),
                        modifier = Modifier.height(20.dp)
                    )
                }
            } else {
                Text("已关闭", color = AppColors.TextSub, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun ACCard(state: HomeUiState, adjust: ((HomeUiState) -> HomeUiState) -> Unit) {
    DeviceCardBase(
        title = "空调",
        icon = Icons.Filled.AcUnit,
        isOn = state.acOn,
        accentColor = AppColors.AccentWarm,
        onToggle = { adjust { it.copy(acOn = it) } }
    ) {
        Crossfade(targetState = state.acOn) { on ->
            if (on) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("${state.acTemp}°C", color = AppColors.AccentWarm, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        MiniCircleBtn(Icons.Filled.Remove) {
                            adjust { it.copy(acTemp = (it.acTemp - 1).coerceIn(16, 30)) }
                        }
                        MiniCircleBtn(Icons.Filled.Add) {
                            adjust { it.copy(acTemp = (it.acTemp + 1).coerceIn(16, 30)) }
                        }
                    }
                }
            } else {
                Text("已关闭", color = AppColors.TextSub, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun CurtainCard(state: HomeUiState, adjust: ((HomeUiState) -> HomeUiState) -> Unit) {
    DeviceCardBase(
        title = "电动窗帘",
        icon = Icons.Filled.Dehaze,
        isOn = state.curtainMode != CurtainMode.CLOSED,
        accentColor = AppColors.Primary,
        showSwitch = false
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            val status = when (state.curtainMode) {
                CurtainMode.OPEN -> "已开启"
                CurtainMode.CLOSED -> "已关闭"
                CurtainMode.PAUSED -> "已暂停"
            }
            Text(status, color = AppColors.TextMain, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TriStateBtn("开", CurtainMode.OPEN, state.curtainMode) { adjust { it.copy(curtainMode = CurtainMode.OPEN) } }
                TriStateBtn("停", CurtainMode.PAUSED, state.curtainMode) { adjust { it.copy(curtainMode = CurtainMode.PAUSED) } }
                TriStateBtn("合", CurtainMode.CLOSED, state.curtainMode) { adjust { it.copy(curtainMode = CurtainMode.CLOSED) } }
            }
        }
    }
}

@Composable
fun PurifierCard(state: HomeUiState, adjust: ((HomeUiState) -> HomeUiState) -> Unit) {
    DeviceCardBase(
        title = "空气净化器",
        icon = Icons.Filled.Air,
        isOn = state.purifierOn,
        accentColor = AppColors.Primary,
        onToggle = { adjust { it.copy(purifierOn = it) } }
    ) {
        Crossfade(targetState = state.purifierOn) { on ->
            if (on) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("运行档位", color = AppColors.TextSub, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..3).forEach { lvl ->
                            val active = state.purifierLevel == lvl
                            val bg by animateColorAsState(if (active) AppColors.Primary else AppColors.Divider)
                            val txt by animateColorAsState(if (active) AppColors.Background else AppColors.TextSub)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .clickable { adjust { it.copy(purifierLevel = lvl) } }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$lvl", color = txt, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                Text("待机中", color = AppColors.TextSub, fontSize = 13.sp)
            }
        }
    }
}

/* ---------------- 细粒度控件 ---------------- */
@Composable
fun MiniCircleBtn(icon: ImageVector, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(32.dp).clip(CircleShape).background(AppColors.Divider)
    ) {
        Icon(icon, null, tint = AppColors.TextMain, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun RowScope.TriStateBtn(
    text: String,
    target: CurtainMode,
    current: CurtainMode,
    onClick: () -> Unit
) {
    val active = target == current
    val bg by animateColorAsState(if (active) AppColors.Primary.copy(alpha = 0.18f) else AppColors.Divider.copy(alpha = 0.4f))
    val border by animateColorAsState(if (active) AppColors.Primary else Color.Transparent)
    val txt by animateColorAsState(if (active) AppColors.Primary else AppColors.TextSub)

    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = txt,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
        )
    }
}

/* ---------------- 底部全局栏 ---------------- */
@Composable
fun BottomGlobalControl(allOff: Boolean, onToggle: () -> Unit) {
    val btnColor by animateColorAsState(if (allOff) AppColors.Primary else AppColors.Danger)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AppColors.CardBg,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        shadowElevation = 16.dp,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("全局控制", color = AppColors.TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (allOff) "点击恢复「回家」模式" else "一键关闭客厅所有设备",
                    color = AppColors.TextSub,
                    fontSize = 12.sp
                )
            }
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(52.dp).clip(CircleShape).background(btnColor)
            ) {
                Icon(
                    Icons.Filled.PowerSettingsNew,
                    contentDescription = "总开关",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/* ---------------- 入口 & 预览 ---------------- */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(color = AppColors.Background, modifier = Modifier.fillMaxSize()) {
                    SmartHomeScreen()
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SmartHomePreview() {
    MaterialTheme {
        Surface(color = AppColors.Background, modifier = Modifier.fillMaxSize()) {
            SmartHomeScreen()
        }
    }
}
```