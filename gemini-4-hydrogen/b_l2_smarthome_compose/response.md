### 设计思路
本页面采用**“温润现代极简（Warm Modern Minimalist）”**设计语言，以低饱和度暖灰（`#F3F5F8`）为画布底色，顶部环境概览区采用深邃曜石蓝黑渐变卡片建立视觉锚点，与下方高纯度白色设备卡片形成清晰的层次对比。色彩体系围绕物理属性分区赋能：主灯（暖琥珀）、空调（冰川蓝）、窗帘（暮光靛）、净化器（森屿绿），设备开启时平滑过渡为主题微光底色。交互动线遵循“环境感知 → 场景一键联动 → 双列单品精调 → 底部全局总控”，结合自定义矢量动画图标、平滑过渡动画与精细触控热区，兼顾质感表达与高频单手操作效率。

```kotlin
package com.smarthome.livingroom.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// ==========================================
// 1. 配色与设计规范常量
// ==========================================

object SmartHomeColors {
    val CanvasBackground = Color(0xFFF3F5F8)
    val CardSurface = Color(0xFFFFFFFF)
    val CardMutedSurface = Color(0xFFF7F8FA)
    val CardBorder = Color(0xFFE7EBF0)

    val HeroDarkStart = Color(0xFF1A2130)
    val HeroDarkEnd = Color(0xFF273248)
    val HeroDivider = Color(0x24FFFFFF)

    val TextPrimary = Color(0xFF171C26)
    val TextSecondary = Color(0xFF6B7485)
    val TextMuted = Color(0xFF9AA3B2)

    val AmberAccent = Color(0xFFF59E0B)
    val AmberTint = Color(0xFFFFF8EB)

    val CyanAccent = Color(0xFF0EA5E9)
    val CyanTint = Color(0xFFF0F9FF)

    val IndigoAccent = Color(0xFF6366F1)
    val IndigoTint = Color(0xFFF2F3FF)

    val EmeraldAccent = Color(0xFF10B981)
    val EmeraldTint = Color(0xFFECFDF5)

    val CoralDanger = Color(0xFFEF4444)
    val CoralTint = Color(0xFFFEF2F2)
}

// ==========================================
// 2. 数据模型与 Mock 数据
