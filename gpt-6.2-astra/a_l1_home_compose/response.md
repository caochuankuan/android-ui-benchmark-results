```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Paper = Color(0xFFFBF9F0)
private val Ink = Color(0xFF1D1913)
private val Muted = Color(0xFF58544C)
private val Butter = Color(0xFFFAEDB8)
private val Pebble = Color(0xFFEBE7DE)
private val Mint = Color(0xFFBCE6C5)
private val RowPaper = Color(0xFFF6F3EA)

private data class Track(val name: String, val artist: String, val art: Int)

private val picks = listOf(
    Track("Jind Mahi (Remix)", "Mastane, Raaginder, Traditional", 0),
    Track("Zikar", "Rito Riba, Saaheal", 1),
    Track("Mangda Wajda", "Talwiinder, Kidd", 2)
)
private val daily = listOf(
    Track("Attach", "Sidhu Moose Wala, Steel Banglez", 3),
    picks[1], picks[2], picks[0]
)

@Composable
private fun Label(
    value: String,
    size: Int,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.Normal,
    color: Color = Ink,
    lines: Int = 1,
    lineHeight: Int = size + 3,
    widthScale: Float = 1f
) {
    Text(
        text = value, modifier = modifier, color = color, maxLines = lines,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            fontFamily = FontFamily.SansSerif, fontWeight = weight,
            fontSize = size.sp, lineHeight = lineHeight.sp, letterSpacing = 0.sp,
            textGeometricTransform = TextGeometricTransform(scaleX = widthScale),
            platformStyle = PlatformTextStyle(includeFontPadding = false)
        )
    )
}

@Composable
fun PixelMusicPage(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier.fillMaxSize().background(Paper).windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(top = 5.dp, bottom = 16.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(37.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    Modifier.fillMaxHeight().background(Butter, CircleShape)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BrandMark()
                    Label("PixelMusic", 16, weight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(34.dp).background(Butter, CircleShape), Alignment.Center) {
                    Canvas(Modifier.size(17.dp)) {
                        val u = size.width / 24f
                        drawCircle(Ink, 5.2f * u, Offset(6.5f * u, 14f * u))
                        drawCircle(Ink, 7f * u, Offset(12f * u, 11.5f * u))
                        drawCircle(Ink, 5f * u, Offset(18f * u, 14.5f * u))
                        drawRect(Ink, Offset(6f * u, 14f * u), Size(12f * u, 5.5f * u))
                    }
                }
                Spacer(Modifier.width(6.dp))
                Box(Modifier.size(34.dp).background(Butter, CircleShape), Alignment.Center) {
                    Icon(Icons.Filled.Settings, "设置", Modifier.size(16.dp), tint = Ink)
                }
            }
            Spacer(Modifier.height(12.dp))
            Label(
                "Glad to see you, Yo! ANSHU. 🍕", 20,
                Modifier.padding(horizontal = 19.dp), FontWeight.Bold, lines = 2
            )
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth().padding(start = 19.dp, end = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Label("Quick Picks", 19, Modifier.weight(1f), FontWeight.Bold)
                Box(
                    Modifier.size(50.dp, 32.dp).background(Pebble, CircleShape),
                    Alignment.Center
                ) {
                    Icon(Icons.Filled.ArrowForward, "更多推荐", Modifier.size(15.dp), tint = Muted)
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(picks) { index, track ->
                    Column(Modifier.width(116.dp)) {
                        Box(Modifier.size(116.dp), Alignment.Center) {
                            Artwork(track.art, Modifier.size(if (index == 2) 106.dp else 116.dp), 17)
                        }
                        Spacer(Modifier.height(5.dp))
                        Label(track.name, 13, Modifier.padding(horizontal = 3.dp), FontWeight.Bold)
                        Label(track.artist, 11, Modifier.padding(horizontal = 3.dp), color = Muted)
                    }
                }
            }
            Spacer(Modifier.height(30.dp))
            Row(
                Modifier.fillMaxWidth().padding(start = 26.dp, end = 24.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    Label("Your\nMix", 32, weight = FontWeight.Bold, lines = 2,
                        lineHeight = 30, widthScale = 1.33f)
                    Spacer(Modifier.height(6.dp))
                    Label("Today's Mix for you", 13, Modifier.padding(start = 5.dp), color = Muted)
                }
                Box(
                    Modifier.padding(top = 2.dp).size(74.dp).shadow(5.dp, CircleShape)
                        .background(Mint, CircleShape),
                    Alignment.Center
                ) {
                    ShuffleMark()
                }
            }
            Spacer(Modifier.height(36.dp))
            DailyMix()
        }
    }
}

@Composable
private fun DailyMix() {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(24.dp)).background(Color(0xFFEFEEE5))
    ) {
        Row(
            Modifier.fillMaxWidth().height(62.dp).background(
                Brush.horizontalGradient(listOf(Color(0xFF75600A), Color(0xFF396247)))
            ).padding(start = 18.dp, end = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Label("DAILY MIX", 19, weight = FontWeight.Bold, color = Color.White,
                    widthScale = 1.18f)
                Label("Based on History", 12, color = Color(0xFFF1EDDC))
            }
            Box(Modifier.size(80.dp, 40.dp)) {
                listOf(27, 32, 37).forEachIndexed { index, side ->
                    Artwork(
                        if (index == 1) 2 else 3,
                        Modifier.align(Alignment.CenterStart).offset(x = (index * 21).dp)
                            .size(side.dp).border(1.5.dp, Color.White, RoundedCornerShape(11.dp)),
                        11
                    )
                }
            }
        }
        Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            daily.forEach { track ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        .background(RowPaper, RoundedCornerShape(9.dp)).padding(9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Artwork(track.art, Modifier.size(41.dp), 8)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Label(track.name, 14, weight = FontWeight.Bold)
                        Label(track.artist, 12, color = Muted)
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(26.dp).background(Pebble, CircleShape), Alignment.Center) {
                        Icon(Icons.Filled.MoreVert, "歌曲选项", Modifier.size(16.dp), tint = Ink)
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandMark() {
    Canvas(Modifier.size(20.dp)) {
        val gold = Color(0xFF796009)
        repeat(3) { i ->
            withTransform({ rotate(i * 120f, center) }) {
                drawOval(gold, Offset(size.width * .16f, size.height * .08f),
                    Size(size.width * .52f, size.height * .68f),
                    style = Stroke(size.width * .15f))
            }
        }
    }
}

@Composable
private fun ShuffleMark() {
    Canvas(Modifier.size(24.dp)) {
        val u = size.width / 24f
        fun segment(x: Int, y: Int, a: Int, b: Int) {
            drawLine(Color(0xFF142C1C), Offset(x * u, y * u), Offset(a * u, b * u), 2.2f * u)
        }
        segment(3, 4, 9, 10)
        segment(3, 20, 20, 4)
        segment(15, 4, 20, 4)
        segment(20, 4, 20, 9)
        segment(14, 14, 20, 20)
        segment(15, 20, 20, 20)
        segment(20, 15, 20, 20)
    }
}

private fun DrawScope.polygon(color: Color, vararg points: Float) {
    val path = Path().apply {
        moveTo(points[0], points[1])
        for (i in 2 until points.size step 2) lineTo(points[i], points[i + 1])
        close()
    }
    drawPath(path, color)
}

@Composable
private fun Artwork(kind: Int, modifier: Modifier, radius: Int) {
    val shape = RoundedCornerShape(radius.dp)
    Box(modifier.clip(shape)) {
        Canvas(Modifier.fillMaxSize()) {
            val random = Random(107 + kind)
            withTransform({
                scale(size.width / 100f, size.height / 100f, Offset.Zero)
            }) {
                fun wash(top: Color, bottom: Color) {
                    drawRect(Brush.verticalGradient(listOf(top, bottom), 0f, 100f),
                        size = Size(100f, 100f))
                }
                when (kind) {
                    0 -> {
                        wash(Color(0xFFF4D8BD), Color(0xFFFFE6B9))
                        polygon(Color(0xFF987447), 0f, 23f, 24f, 19f, 50f, 26f,
                            81f, 22f, 100f, 27f, 100f, 36f, 0f, 36f)
                        drawRect(Brush.verticalGradient(
                            listOf(Color(0xFFE4AE37), Color(0xFF895820)), 29f, 100f
                        ), Offset(0f, 29f), Size(100f, 71f))
                        repeat(760) {
                            val x = random.nextFloat() * 100f
                            val y = 31f + random.nextFloat() * 71f
                            drawLine(if (it % 3 == 0) Color(0xFF756023) else Color(0xFFDBA33F),
                                Offset(x, y), Offset(x + 1.3f, y - 3f), .7f)
                        }
                        repeat(65) {
                            drawCircle(Color(0xFF65532F).copy(alpha = .7f),
                                random.nextFloat() * 5 + 1,
                                Offset(random.nextFloat() * 21, random.nextFloat() * 16 + 4))
                        }
                        drawCircle(Color(0xFF966242), 7f, Offset(34f, 44f))
                        polygon(Color(0xFFAF7953), 28f, 43f, 38f, 45f, 44f, 65f,
                            65f, 75f, 48f, 88f, 31f, 98f, 6f, 87f, 15f, 69f)
                        repeat(19) {
                            val x = 9f + random.nextFloat() * 28f
                            drawLine(Color(0xFFDEAA7A), Offset(x, 86f),
                                Offset(x + 9f, 61f + random.nextFloat() * 14), .6f)
                        }
                    }
                    1 -> {
                        wash(Color(0xFFF5EEA3), Color(0xFFD8CC91))
                        drawRect(Color(0xFFB43959), size = Size(100f, 100f), style = Stroke(5f))
                        drawRect(Color(0xFF463C30), Offset(10f, 53f), Size(27f, 35f))
                        drawCircle(Color(0xFF211F1B), 9f, Offset(23f, 73f))
                        polygon(Color(0xFF19241C), 48f, 46f, 68f, 37f, 85f, 44f,
                            96f, 75f, 74f, 99f, 59f, 99f, 68f, 77f, 38f, 95f,
                            19f, 88f, 48f, 65f)
                        drawOval(Color(0xFFBD906F), Offset(65f, 29f), Size(16f, 20f))
                        polygon(Ink, 63f, 38f, 65f, 28f, 75f, 24f, 84f, 30f, 82f, 39f, 76f, 32f)
                    }
                    2 -> {
                        wash(Color(0xFF101316), Color(0xFF463C31))
                        polygon(Color(0xFF17191A), 8f, 100f, 20f, 74f, 43f, 62f,
                            72f, 63f, 97f, 78f, 100f, 100f)
                        drawOval(Color(0xFFD9C9A6), Offset(32f, 17f), Size(43f, 46f))
                        drawOval(Color(0xFF181817), Offset(31f, 35f), Size(16f, 10f))
                        drawOval(Color(0xFF181817), Offset(56f, 35f), Size(15f, 10f))
                        polygon(Ink, 51f, 43f, 56f, 51f, 47f, 51f)
                        drawLine(Ink, Offset(39f, 55f), Offset(66f, 56f), 1.8f)
                    }
                    else -> {
                        wash(Color.White, Color(0xFFE2E1DB))
                        repeat(3) {
                            val x = 13f + it * 27f
                            drawCircle(Ink, 6f, Offset(x + 8f, 49f + it * 2f))
                            polygon(Ink, x, 58f, x + 14f, 56f, x + 21f, 81f,
                                x + 14f, 80f, x + 15f, 100f, x + 1f, 100f, x + 3f, 78f)
                        }
                    }
                }
                repeat(260) {
                    drawCircle(Color.White.copy(alpha = .13f), random.nextFloat() * .8f,
                        Offset(random.nextFloat() * 100f, random.nextFloat() * 100f))
                }
            }
        }
        if (kind == 1 || kind == 3) {
            Label(
                if (kind == 1) "ज़िकर" else "ATTACH",
                if (kind == 1) 27 else 9,
                Modifier.align(Alignment.TopCenter).padding(top = 2.dp),
                FontWeight.Black, Color(if (kind == 1) 0xFFA92448 else 0xFFB82E17)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 341, heightDp = 640)
@Composable
private fun PixelMusicPreview() {
    PixelMusicPage()
}
```

1. **布局基准**：按参考图的 341 像素宽度建立 341dp 预览；推荐封面为 116dp，间距为 10dp，第三张自然露出一部分。页面纵向滚动，推荐栏独立横向滚动，系统栏通过 `safeDrawing` 避让。
2. **配色与形状**：用近似取色的纸白 `#FBF9F0`、淡黄 `#FAEDB8` 和薄荷绿 `#BCE6C5` 区分背景、工具栏和随机播放按钮。Daily Mix 使用赭黄到深绿的横向渐变与 24dp 外圆角。
3. **字形与封面**：`Your Mix` 使用 32sp 粗体、30sp 行高和横向扩展来接近原图的宽体字形；封面按原图构图绘制为本地矢量占位，不依赖网络或图片资源。代码面向已启用 Compose Material 3、Material Icons Core 和 Preview 的工程，未实际运行编译验证。