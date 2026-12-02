**设计思路**：整体采用深色「静谧夜航」配色（深海军蓝底 + 琥珀金主强调色），营造夜间客厅控制中心的沉浸质感，四类设备分别赋予琥珀 / 冰蓝 / 紫罗兰 / 薄荷绿的功能色，形成清晰的视觉语义。排版遵循 24/16/13/11sp 四级字阶与 28/24/18dp 三级圆角规范，环境概览用渐变大卡承载核心数据并支持展开查看 CO₂ / 噪音 / 光照等次级指标。场景切换会真实联动四台设备的默认状态（亮度、温度、窗帘开合、净化档位），手动调节任一设备则自动降级为「自定义模式」。窗帘使用 `Animatable` 实现可中途暂停的真实开合动画，卡片背景 / 描边 / 缩放 / 数字切换均带过渡动画，底部常驻功耗估算与一键总开关。

```kotlin
package com.example.smarthome.livingroom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/* ---------------- 配色规范 ---------------- */
private val BgTop = Color(0xFF121826)
private val BgBottom = Color(0xFF0B0F16)
private val BgCard = Color(0xFF161D29)
private val StrokeSoft = Color(0xFF243040)
private val TextPrimary = Color(0xFFF2F5F9)
private val TextSecondary = Color(0xFF9AA7B8)
private val TextTertiary = Color(0xFF5C6B7E)
private val AccentAmber = Color(0xFFFFC46B)   // 主灯 / 全局强调
private val AccentIce = Color(0xFF7DD3FC)     // 空调
private val AccentViolet = Color(0xFFC4B5FD)  // 窗帘
private val AccentMint = Color(0xFF6EE7B7)    // 净化器 / 空气优
private val AccentDanger = Color(0xFFFF8A80)  // 一键全关

/* ---------------- Mock 数据与状态 ---------------- */
enum class CurtainState { OPEN, PAUSED, CLOSED }
enum class PurifierMode(val label: String) { AUTO("自动"), SLEEP("静音"), TURBO("强力") }

data class Scene(val id: String, val name: String, val emoji: String, val desc: String)

private val mockScenes = listOf(
    Scene("home", "回家", "🏠", "灯光渐亮 · 窗帘开启 · 净化自动"),
    Scene("movie", "观影", "🎬", "氛围低亮 · 窗帘闭合 · 净化静音"),
    Scene("guest", "会客", "🛋️", "全亮迎客 · 温度 2