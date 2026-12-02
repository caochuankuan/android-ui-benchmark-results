```kotlin
package com.example.uireplica

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import java.util.Locale
import kotlin.math.roundToInt

private data class Track(val title: String, val artist: String, val duration: Int)
private val tracks = listOf(Track("Husn", "Anuv Jain", 217), Track("Baarishein", "Anuv Jain", 207), Track("Alag Aasmaan", "Anuv Jain", 212))
private val ink = Color(0xFF064B3F); private val green = Color(0xFF116451); private val mint = Color(0xFFC5E5D9); private val blue = Color(0xFFA4CCDF); private val dock = Color(0xFFDCEDE7)
private fun clock(seconds: Int) = String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)

@Composable
fun NowPlayingScreen(onCollapse: () -> Unit = {}) {
    var index by remember { mutableIntStateOf(0) }; var seconds by remember { mutableIntStateOf(4) }; var playing by remember { mutableStateOf(true) }
    var shuffle by remember { mutableStateOf(false) }; var repeat by remember { mutableStateOf(false) }; var favorites by remember { mutableStateOf(setOf<Int>()) }; var panel by remember { mutableStateOf<String?>(null) }; var menu by remember { mutableStateOf(false) }
    val track = tracks[index]; val liked = index in favorites
    fun select(i: Int) { index = i; seconds = 0 }
    fun step(direction: Int) { select(if (shuffle) tracks.indices.filter { it != index }.random() else (index + direction + tracks.size) % tracks.size) }
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF77B5A1), Color(0xFF99C5B7), Color(0xFF78B6A3)))).windowInsetsPadding(WindowInsets.safeDrawing), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 440.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, top = 13.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().height(30.dp), verticalAlignment = Alignment.CenterVertically) { Key(Icons.Default.ExpandMore, "Collapse player", Modifier.size(30.dp), mint, action = onCollapse); Spacer(Modifier.width(12.dp)); Text("Now Playing", Modifier.weight(1f), color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp); Key(Icons.Default.Devices, "Audio output", Modifier.size(36.dp, 30.dp), mint, 12, 16, 5) { panel = "Audio output" }; Spacer(Modifier.width(3.dp)); Key(Icons.Default.QueueMusic, "Play queue", Modifier.size(36.dp, 30.dp), mint, 12, 16, 5, true) { panel = "Play queue" } }
            Spacer(Modifier.height(20.dp)); AlbumArt(); Spacer(Modifier.height(23.dp))
            Row(Modifier.fillMaxWidth().heightIn(min = 42.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f).padding(end = 8.dp)) { Text(track.title, color = ink, fontSize = 19.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, letterSpacing = 0.sp); Text(track.artist, color = Color(0xFF326D61), fontSize = 14.sp, lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, letterSpacing = 0.sp) }; Key(Icons.Default.Lyrics, "Lyrics", Modifier.size(35.dp), mint, 17, 16, 5) { panel = "Lyrics" }; Spacer(Modifier.width(2.dp)); Box { Key(Icons.Default.MoreVert, "More options", Modifier.size(35.dp), mint, 17, 16, 5, true) { menu = true }; DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) { DropdownMenuItem(text = { Text("Restart track") }, onClick = { seconds = 0; menu = false }); DropdownMenuItem(text = { Text("Track info") }, onClick = { menu = false; panel = "Track info" }) } } }
            Spacer(Modifier.height(10.dp)); SeekBar(seconds.toFloat() / track.duration) { seconds = (it * track.duration).roundToInt() }; Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth().heightIn(min = 16.dp), contentAlignment = Alignment.Center) { Text(clock(seconds), Modifier.align(Alignment.CenterStart), color = ink, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp); Text("HI-RES LOSSLESS", Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF83B5A5)).padding(horizontal = 8.dp, vertical = 2.dp), color = ink, fontSize = 9.sp, lineHeight = 12.sp, letterSpacing = 0.sp); Text(clock(track.duration), Modifier.align(Alignment.CenterEnd), color = ink, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp) }
            Spacer(Modifier.height(23.dp))
            Row(Modifier.widthIn(max = 230.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) { Key(Icons.Default.SkipPrevious, "Previous track", Modifier.weight(1f).height(58.dp), green, 30, 18, tint = Color.White) { step(-1) }; Key(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, if (playing) "Pause" else "Play", Modifier.weight(1f).height(58.dp), blue, 21, 24, tint = Color(0xFF092C36)) { playing = !playing }; Key(Icons.Default.SkipNext, "Next track", Modifier.weight(1f).height(58.dp), green, 30, 18, tint = Color.White) { step(1) } }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.widthIn(max = 208.dp).fillMaxWidth().height(46.dp).clip(RoundedCornerShape(24.dp)).background(dock).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) { val off = Color(0xFFC9DCD6); Key(Icons.Default.Shuffle, if (shuffle) "Turn shuffle off" else "Turn shuffle on", Modifier.weight(1f).fillMaxHeight(), if (shuffle) blue else off, 20, 17, 6) { shuffle = !shuffle }; Key(Icons.Default.Repeat, if (repeat) "Turn repeat off" else "Turn repeat on", Modifier.weight(1f).fillMaxHeight(), if (repeat) blue else off, 6, 17) { repeat = !repeat }; Key(if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, if (liked) "Remove from favorites" else "Add to favorites", Modifier.weight(1f).fillMaxHeight(), if (liked) blue else off, 20, 17, 6, true) { favorites = if (liked) favorites - index else favorites + index } }
        }
    }
    panel?.let { name -> AlertDialog(onDismissRequest = { panel = null }, title = { Text(name) }, text = { Column(Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState())) { when (name) { "Play queue" -> tracks.forEachIndexed { i, item -> TextButton(onClick = { select(i); panel = null }) { Text(item.title, fontWeight = if (i == index) FontWeight.Bold else FontWeight.Normal) } }; "Audio output" -> Text("This device"); "Lyrics" -> Text("No lyrics available for ${track.title}."); else -> Text("${track.title}\n${track.artist}\n${clock(track.duration)}") } } }, confirmButton = { TextButton(onClick = { panel = null }) { Text("Close") } }) }
}

@Composable
private fun Key(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, modifier: Modifier, fill: Color, radius: Int = 50, glyph: Int = 17, inner: Int = radius, mirrored: Boolean = false, tint: Color = ink, action: () -> Unit) {
    val start = if (mirrored) inner else radius; val end = if (mirrored) radius else inner
    Box(modifier.clip(RoundedCornerShape(topStart = start.dp, topEnd = end.dp, bottomEnd = end.dp, bottomStart = start.dp)).background(fill).clickable(role = Role.Button, onClickLabel = label, onClick = action), contentAlignment = Alignment.Center) { Icon(icon, contentDescription = label, modifier = Modifier.size(glyph.dp), tint = tint) }
}

@Composable
private fun SeekBar(fraction: Float, onSeek: (Float) -> Unit) {
    val seek by rememberUpdatedState(onSeek)
    Canvas(Modifier.fillMaxWidth().height(24.dp).semantics { contentDescription = "Playback position"; progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f); setProgress { seek(it.coerceIn(0f, 1f)); true } }.pointerInput(Unit) { detectTapGestures { seek(((it.x - 6.dp.toPx()) / (size.width - 12.dp.toPx()).coerceAtLeast(1f)).coerceIn(0f, 1f)) } }.pointerInput(Unit) { detectHorizontalDragGestures { change, _ -> seek(((change.position.x - 6.dp.toPx()) / (size.width - 12.dp.toPx()).coerceAtLeast(1f)).coerceIn(0f, 1f)) } }) { val left = 6.dp.toPx(); val right = (size.width - left).coerceAtLeast(left); val y = center.y; val x = left + (right - left) * fraction; drawLine(Color(0xFF639D8F), Offset(left, y), Offset(right, y), 3.dp.toPx(), StrokeCap.Round); drawLine(green, Offset(left, y), Offset(x, y), 3.dp.toPx(), StrokeCap.Round); drawCircle(ink, 1.dp.toPx(), Offset(right, y)); drawCircle(ink, left, Offset(x, y)) }
}

@Composable
private fun AlbumArt() {
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)).semantics { contentDescription = "Husn album artwork" }) {
        Canvas(Modifier.matchParentSize()) { scale(size.width / 246f, size.height / 246f, Offset.Zero) { drawRect(Brush.linearGradient(listOf(Color(0xFF375E52), Color(0xFF648779), Color(0xFF274D43)), Offset.Zero, Offset(246f, 246f)), size = Size(246f, 246f)); drawOval(Color(0xFF375C50), Offset(-42f, 150f), Size(323f, 33f)); drawRect(Brush.verticalGradient(listOf(Color(0xFF234A43), Color(0xFF55796C), Color(0xFF21443B)), 157f, 246f), Offset(0f, 157f), Size(246f, 89f)); for (i in 0..64) { val y = 158f + (i * 37 % 87); val x = (i * 79 % 246).toFloat(); drawOval(if (i % 3 == 0) Color(0xFF0D3029).copy(alpha = .46f) else Color(0xFF9AB9A6).copy(alpha = .15f), Offset(x - 24f, y), Size(12f + i % 9 * 6f, .5f + i % 4 * .42f)) }; grove(); scale(1f, -.34f, Offset(0f, 200f)) { figures(.34f) }; figures(1f) } }
        Text("H  U  S  N", Modifier.align(Alignment.TopCenter).padding(top = maxWidth * .112f), color = Color(0xFFD5E0D3), fontFamily = FontFamily.Serif, fontSize = 14.sp, lineHeight = 18.sp, letterSpacing = 0.sp)
        Text("A N U V   J A I N", Modifier.align(Alignment.BottomCenter).padding(bottom = maxWidth * .048f), color = Color(0xFFB7CCC0), fontFamily = FontFamily.Serif, fontSize = 8.sp, lineHeight = 11.sp, letterSpacing = 0.sp)
    }
}
private fun DrawScope.grove() {
    drawPath(Path().apply { moveTo(205f, 174f); cubicTo(225f, 148f, 197f, 122f, 214f, 89f); cubicTo(229f, 59f, 209f, 53f, 198f, 39f); lineTo(244f, 33f); cubicTo(237f, 91f, 253f, 135f, 237f, 175f); close() }, Brush.horizontalGradient(listOf(Color(0xFF102E27), Color(0xFF587B6C), Color(0xFF1F4339)), 205f, 246f))
    for ((x, y, r) in listOf(142f to (28f to 14f), 164f to (21f to 21f), 186f to (11f to 22f), 205f to (35f to 31f), 231f to (52f to 25f), 243f to (15f to 30f), 11f to (52f to 15f), 24f to (69f to 23f), 9f to (87f to 19f), 35f to (79f to 12f))) { val (cy, radius) = y to r; drawOval(Brush.radialGradient(listOf(Color(0xFF8AAB97), Color(0xFF395D50), Color(0xFF0C2821)), Offset(x - radius * .4f, cy - radius * .55f), radius * 1.65f), Offset(x - radius, cy - radius), Size(radius * 2f, radius * 2f)) }
    drawOval(Color(0xFF071C16), Offset(188f, 14f), Size(30f, 32f)); drawOval(Color(0xFF102E27), Offset(220f, 123f), Size(12f, 35f)); drawRect(Color(0xFF254A40), Offset(0f, 133f), Size(37f, 33f)); drawPath(Path().apply { moveTo(0f, 131f); lineTo(27f, 130f); lineTo(44f, 110f); lineTo(66f, 135f); lineTo(61f, 137f); lineTo(45f, 120f); lineTo(37f, 135f); lineTo(0f, 136f); close() }, Color(0xFF193C33))
}
private fun DrawScope.figures(alpha: Float) {
    fun figure(light: Color, dark: Color, outline: Path.() -> Unit) = drawPath(Path().apply(outline), Brush.horizontalGradient(listOf(dark, light, dark), 100f, 139f), alpha = alpha)
    figure(Color(0xFF789787), Color(0xFF172F29)) { moveTo(117f, 78f); cubicTo(113f, 64f, 131f, 64f, 131f, 75f); lineTo(128f, 84f); cubicTo(141f, 93f, 142f, 105f, 137f, 123f); lineTo(137f, 153f); lineTo(134f, 189f); lineTo(139f, 194f); lineTo(128f, 195f); lineTo(124f, 153f); lineTo(116f, 122f); lineTo(117f, 97f); lineTo(122f, 83f); close() }
    figure(Color(0xFFE690A4), Color(0xFF853D56)) { moveTo(111f, 153f); lineTo(123f, 154f); lineTo(120f, 175f); lineTo(120f, 193f); lineTo(127f, 198f); lineTo(125f, 201f); lineTo(111f, 200f); lineTo(112f, 195f); lineTo(109f, 175f); close() }
    figure(Color(0xFFF49AAD), Color(0xFF9E4763)) { moveTo(112f, 101f); cubicTo(103f, 98f, 109f, 85f, 115f, 83f); cubicTo(124f, 82f, 128f, 93f, 122f, 98f); lineTo(120f, 104f); cubicTo(129f, 109f, 126f, 119f, 122f, 127f); cubicTo(121f, 135f, 126f, 143f, 129f, 152f); cubicTo(121f, 158f, 108f, 158f, 99f, 151f); cubicTo(102f, 140f, 108f, 133f, 108f, 124f); cubicTo(104f, 117f, 106f, 108f, 112f, 101f); close() }
    drawPath(Path().apply { moveTo(112f, 108f); quadraticBezierTo(114f, 115f, 122f, 120f); quadraticBezierTo(132f, 112f, 135f, 99f) }, Color(0xFFD97F96), alpha = alpha, style = Stroke(3.8f, cap = StrokeCap.Round))
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 282, heightDp = 640)
@Composable
private fun NowPlayingPreview() { MaterialTheme(colorScheme = lightColorScheme(primary = green, onSurface = ink)) { NowPlayingScreen() } }
```

1. **按参考图定标**：以 `282dp` 内容视口为基准，封面为 `246 × 246dp`，圆角 `12dp`；主控制区高 `58dp`，底部胶囊为 `208 × 46dp`。较宽屏幕限制内容宽度，较短屏幕可纵向滚动，系统栏由 `WindowInsets.safeDrawing` 避让。
2. **封面与配色**：用 Canvas 重绘墨绿水面、树冠、粉色人物及倒影，无需图片资源。色值为依据截图的视觉近似值，未做像素级取样；外侧深色边框按设备外框处理，不绘入页面。
3. **预览与交互**：依赖 Compose Material 3、`ui-tooling-preview` 和 `material-icons-extended`。进度拖动、切歌、队列及收藏均使用本地 Mock 状态，不播放实际音频；此处未运行 Android 构建或预览验证。