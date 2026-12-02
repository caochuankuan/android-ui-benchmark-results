页面用墨绿环境概览、浅灰底色和白色设备卡片建立层级，让温湿度、空气质量和设备状态一眼可读。四个横向场景会一次性应用设备预设；手动修改设备后，场景高亮会取消，避免把自定义状态误标为预设。底部总控始终可见：一键关闭会关闭三台电器并暂停窗帘，在线数则独立显示，不随电源状态变化。以下单文件使用 Compose Material 3、`material-icons-extended` 和 `ui-tooling-preview`，设备状态均为本地 Mock。

```kotlin
package com.example.smarthome
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val CanvasColor = Color(0xFFF2F5F3); private val Ink = Color(0xFF172623); private val Muted = Color(0xFF4F625D)
private val Forest = Color(0xFF176B58); private val Deep = Color(0xFF17352E); private val Mint = Color(0xFFC9ECD5); private val Amber = Color(0xFFFFDEA0)
private val Line = Color(0xFFDCE6E0); private val CardShape = RoundedCornerShape(8.dp)
private val RoomColors = lightColorScheme(primary = Forest, onPrimary = Color.White, background = CanvasColor, surface = Color.White, onSurface = Ink)
private enum class Curtain(val label: String, val hint: String) { OPEN("开", "打开窗帘"), CLOSE("合", "合上窗帘"), PAUSE("停", "暂停窗帘") }
private enum class Fan(val label: String) { LOW("低"), MEDIUM("中"), HIGH("高") }
private data class Devices(val light: Boolean, val brightness: Int, val ac: Boolean, val target: Int, val curtain: Curtain, val purifier: Boolean, val fan: Fan) {
    val anyActive: Boolean get() = light || ac || curtain != Curtain.PAUSE || purifier
}
private val HomeDevices = Devices(true, 75, true, 24, Curtain.OPEN, true, Fan.MEDIUM)
private enum class Scene(val label: String, val icon: ImageVector, val preset: Devices) {
    HOME("回家", Icons.Default.Home, HomeDevices),
    MOVIE("观影", Icons.Default.Movie, Devices(true, 18, true, 24, Curtain.CLOSE, true, Fan.LOW)),
    GUEST("会客", Icons.Default.Groups, Devices(true, 100, true, 23, Curtain.OPEN, true, Fan.HIGH)),
    SLEEP("睡眠", Icons.Default.Bedtime, Devices(false, 10, true, 26, Curtain.CLOSE, true, Fan.LOW))
}
private data class Environment(val temperature: Int = 24, val humidity: Int = 52, val airQuality: String = "优", val online: Int = 4)
private val MockEnvironment = Environment()

@Composable
fun LivingRoomControlCenter(modifier: Modifier = Modifier) {
    var devices by remember { mutableStateOf(HomeDevices) }; var scene by remember { mutableStateOf<Scene?>(Scene.HOME) }
    fun update(next: Devices) { if (next != devices) { devices = next; scene = null } }
    MaterialTheme(colorScheme = RoomColors) {
        Scaffold(modifier = modifier, containerColor = CanvasColor, bottomBar = {
            PowerBar(devices.anyActive) { update(if (devices.anyActive) devices.copy(light = false, ac = false, curtain = Curtain.PAUSE, purifier = false) else devices.copy(light = true, ac = true, curtain = Curtain.OPEN, purifier = true)) }
        }) { insets ->
            Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.widthIn(max = 680.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("客厅控制中心", Modifier.padding(horizontal = 16.dp).semantics { heading() }, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    EnvironmentBand(MockEnvironment)
                    SectionTitle("快捷场景"); ScenePicker(scene) { scene = it; devices = it.preset }
                    SectionTitle("设备控制"); DeviceGrid(devices, ::update)
                }
            }
        }
    }
}

@Composable private fun SectionTitle(title: String) = Text(title, Modifier.padding(horizontal = 16.dp).semantics { heading() }, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
@Composable private fun EnvironmentBand(env: Environment) {
    Column(Modifier.fillMaxWidth().background(Deep).padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("室内环境", Modifier.weight(1f).semantics { heading() }, color = Color.White, fontWeight = FontWeight.SemiBold)
            Box(Modifier.size(7.dp).background(Mint, CircleShape)); Spacer(Modifier.width(6.dp)); Text("${env.online} 台设备在线", color = Mint, fontSize = 12.sp)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Metric("温度", "${env.temperature}°C", Color.White, Modifier.weight(1f)); Metric("相对湿度", "${env.humidity}%", Color.White, Modifier.weight(1f))
            Metric("空气质量 · PM2.5", env.airQuality, Amber, Modifier.weight(1.15f))
        }
    }
}
@Composable private fun Metric(label: String, value: String, tint: Color, modifier: Modifier) {
    Column(modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(value, color = tint, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold); Text(label, color = Mint, fontSize = 12.sp)
    }
}
@Composable private fun ScenePicker(selected: Scene?, onSelect: (Scene) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Scene.values().forEach { item ->
            val active = item == selected; val background by animateColorAsState(if (active) Forest else Color.White, tween(180), label = "scene")
            val foreground = if (active) Color.White else Ink
            Column(Modifier.widthIn(min = 70.dp).clip(CardShape).background(background).selectable(active, role = Role.Tab, onClick = { onSelect(item) }).padding(horizontal = 12.dp, vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Icon(item.icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = foreground); Text(item.label, color = foreground, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
@Composable private fun DeviceGrid(d: Devices, update: (Devices) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DeviceCard("主灯", Icons.Default.Lightbulb, d.light, Modifier.weight(1f), { update(d.copy(light = it)) }) {
                Text("亮度 ${d.brightness}%", color = Muted, fontSize = 13.sp)
                Slider(d.brightness.toFloat(), { update(d.copy(brightness = it.roundToInt())) }, Modifier.fillMaxWidth().semantics { contentDescription = "主灯亮度"; stateDescription = "${d.brightness}%" }, enabled = d.light, valueRange = 1f..100f)
            }
            DeviceCard("空调", Icons.Default.AcUnit, d.ac, Modifier.weight(1f), { update(d.copy(ac = it)) }) {
                Text("目标温度", color = Muted, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    StepButton(Icons.Default.Remove, "降低目标温度", d.ac && d.target > 16) { update(d.copy(target = d.target - 1)) }
                    Text("${d.target}°", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    StepButton(Icons.Default.Add, "提高目标温度", d.ac && d.target < 30) { update(d.copy(target = d.target + 1)) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DeviceCard("电动窗帘", Icons.Default.Curtains, d.curtain != Curtain.PAUSE, Modifier.weight(1f)) {
                Text(when (d.curtain) { Curtain.OPEN -> "打开"; Curtain.CLOSE -> "合上"; Curtain.PAUSE -> "已暂停" }, color = Muted, fontSize = 13.sp)
                Segments(Curtain.values().toList(), d.curtain, { it.label }, { it.hint }) { update(d.copy(curtain = it)) }
            }
            DeviceCard("空气净化器", Icons.Default.Air, d.purifier, Modifier.weight(1f), { update(d.copy(purifier = it)) }) {
                Text("档位 · ${d.fan.label}", color = Muted, fontSize = 13.sp)
                Segments(Fan.values().toList(), d.fan, { it.label }, { "${it.label}档" }, enabled = d.purifier) { update(d.copy(fan = it)) }
            }
        }
    }
}
@Composable private fun DeviceCard(title: String, icon: ImageVector, active: Boolean, modifier: Modifier, onToggle: ((Boolean) -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val badge by animateColorAsState(if (active) Mint else CanvasColor, tween(180), label = "device")
    Surface(modifier, shape = CardShape, color = Color.White, border = BorderStroke(1.dp, Line)) {
        Column(Modifier.fillMaxWidth().padding(10.dp)) {
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Box(Modifier.size(34.dp).background(badge, CardShape), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = if (active) Deep else Muted)
                }
                if (onToggle != null) Switch(active, onToggle, Modifier.semantics { contentDescription = "$title 电源" })
            }
            Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp)); content()
        }
    }
}
@Composable private fun StepButton(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick, modifier = Modifier.size(48.dp), enabled = enabled) {
        Box(Modifier.size(30.dp).background(CanvasColor, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, label, Modifier.size(18.dp), tint = if (enabled) Forest else Muted)
        }
    }
}
@Composable private fun <T> Segments(options: List<T>, selected: T, label: (T) -> String, description: (T) -> String, enabled: Boolean = true, onSelect: (T) -> Unit) {
    Row(Modifier.fillMaxWidth().height(48.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        options.forEach { option ->
            val active = option == selected
            val fill by animateColorAsState(if (active && enabled) Mint else CanvasColor, tween(180), label = "segment")
            Box(Modifier.weight(1f).fillMaxHeight().clip(CardShape).selectable(active, enabled = enabled, role = Role.RadioButton, onClick = { onSelect(option) }).clearAndSetSemantics {
                contentDescription = description(option); role = Role.RadioButton; this.selected = active
                if (enabled) onClick { onSelect(option); true } else disabled()
            }, contentAlignment = Alignment.Center) {
                Box(Modifier.fillMaxWidth().height(32.dp).background(fill, CardShape), contentAlignment = Alignment.Center) {
                    Text(label(option), color = if (active && enabled) Deep else Muted, fontSize = 13.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}
@Composable private fun PowerBar(anyActive: Boolean, onClick: () -> Unit) {
    Surface(color = Color.White, shadowElevation = 4.dp) {
        Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Button(onClick, Modifier.widthIn(max = 648.dp).fillMaxWidth().heightIn(min = 48.dp), shape = CardShape) {
                Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(8.dp)); Text(if (anyActive) "一键关闭" else "一键开启", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable private fun LivingRoomControlCenterPreview() { LivingRoomControlCenter() }
```