```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 从设计图中提取的全局颜色
val BackgroundColor = Color(0xFFF4F1EA)
val DarkTextColor = Color(0xFF1A1A1A)
val GrayTextColor = Color(0xFF737373)
val LogoYellow = Color(0xFFF0E391)
val IconDarkBg = Color(0xFF262626)
val ArrowBgColor = Color(0xFFEAEAEA)
val GreenButtonColor = Color(0xFFB5E2B9)
val DarkGreenCardColor = Color(0xFF5F6827)

@Composable
fun PixelMusicScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { TopBar() }
        item { Greeting() }
        item { QuickPicksHeader() }
        item { QuickPicksList() }
        item { YourMixHeader() }
        item { DailyMixCard() }
        item { TrackItem() }
    }
}

@Composable
fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左侧 Logo 胶囊
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(LogoYellow)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE6D67A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Headset,
                    contentDescription = "Logo",
                    tint = DarkTextColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "PixelMusic",
                color = DarkTextColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 右侧功能图标
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(IconDarkBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Cloud,
                    contentDescription = "Cloud",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(IconDarkBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.WbSunny,
                    contentDescription = "Sun",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun Greeting() {
    Text(
        text = "Glad to see you, Yo! ANSHU. 🍕",
        color = DarkTextColor,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
    )
}

@Composable
fun QuickPicksHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Quick Picks",
            color = DarkTextColor,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(ArrowBgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowForward,
                contentDescription = "Next",
                tint = DarkTextColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

data class QuickPickItem(val title: String, val subtitle: String, val color: Color)

@Composable
fun QuickPicksList() {
    // 模拟数据与渐变色
    val data = listOf(
        QuickPickItem("Jind Mahi (Rem...", "Mastane, Raaginder,...", Color(0xFFE8E0C8)),
        QuickPickItem("Zikar", "Rito Riba, Saaheal", Color(0xFFE8C94A)),
        QuickPickItem("Mangda W...", "Talwiinder, Kid...", Color(0xFF2A2A2A))
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(data) { item ->
            Column(modifier = Modifier.width(140.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(item.color, item.color.copy(alpha = 0.6f))
                            )
                        )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.title,
                    color = DarkTextColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    color = GrayTextColor,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun YourMixHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Your\nMix",
                color = DarkTextColor,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 44.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Today's Mix for you",
                color = GrayTextColor,
                fontSize = 14.sp
            )
        }
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(GreenButtonColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Shuffle,
                contentDescription = "Shuffle",
                tint = DarkTextColor,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
fun DailyMixCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(DarkGreenCardColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "DAILY MIX",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Based on History",
                    color = Color(0xFFBCC28E),
                    fontSize = 14.sp
                )
            }

            // 用 Canvas 绘制类似原图的载具与人群轮廓徽章
            Canvas(modifier = Modifier.size(120.dp, 60.dp)) {
                // 背景人群剪影
                drawCircle(Color(0x44FFFFFF), radius = 12f, center = Offset(size.width - 20f, size.height - 10f))
                drawCircle(Color(0x44FFFFFF), radius = 16f, center = Offset(size.width - 50f, size.height - 15f))
                drawCircle(Color(0x44FFFFFF), radius = 10f, center = Offset(size.width - 80f, size.height - 20f))
                drawCircle(Color(0x44FFFFFF), radius = 14f, center = Offset(size.width - 110f, size.height - 10f))

                // 车身轮廓
                val path = Path().apply {
                    moveTo(30f, size.height - 20f)
                    lineTo(30f, size.height - 40f)
                    lineTo(50f, size.height - 40f)
                    lineTo(60f, size.height - 55f)
                    lineTo(90f, size.height - 55f)
                    lineTo(90f, size.height - 20f)
                    close()
                }
                drawPath(path = path, color = Color.White, style = Stroke(width = 2f))
                
                // 车轮
                drawCircle(Color.White, radius = 6f, center = Offset(45f, size.height - 20f), style = Stroke(width = 2f))
                drawCircle(Color.White, radius = 6f, center = Offset(75f, size.height - 20f), style = Stroke(width = 2f))

                // 红色装饰点
                val markerPath = Path().apply {
                    moveTo(50f, size.height - 40f)
                    lineTo(55f, size.height - 45f)
                    lineTo(60f, size.height - 40f)
                    lineTo(55f, size.height - 35f)
                    close()
                }
                drawPath(markerPath, color = Color(0xFFE05555))
            }
        }
    }
}

@Composable
fun TrackItem() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 专辑封面占位
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFE0E0E0), Color(0xFFBDBDBD))
                    )
                )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Attach",
                color = DarkTextColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Sidhu Moose Wala, Steel Bangl...",
                color = GrayTextColor,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0xFFF0F0F0)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "More options",
                tint = Color.Black,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PixelMusicScreenPreview() {
    MaterialTheme {
        PixelMusicScreen()
    }
}
```

### 关键还原细节说明：
1. **安全区与滚动处理**：主页面采用 `LazyColumn` 配合 `statusBarsPadding()` 和 `navigationBarsPadding()` 完美避让状态栏和导航栏，并且在底部保留了 `24.dp` 的 `contentPadding` 以免内容贴底，支持长内容平滑滚动。
2. **特色徽章 Canvas 绘制**：Daily Mix 卡片右侧的“车载人群”特殊徽章，没有使用切图，而是使用 `Canvas` 的 `Path`、`drawCircle`、`drawPath` 手动绘制了人群轮廓、车体边框和红色点缀，高度还原了设计图中的手绘感。
3. **字体层级与间距**："Your Mix" 使用了超大号 `44.sp` 的 `Bold` 加粗字体，并配合 `lineHeight = 44.sp` 实现紧凑换行；整体各模块的左右统一 `padding(horizontal = 20.dp)`，保证视觉呈现与原图一致的边距呼吸感。