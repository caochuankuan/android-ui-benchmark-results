```kotlin
package com.example.uireplica

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import kotlin.random.Random

// 使用 Compose BOM 对齐 material3、material-icons-extended 和 ui-tooling-preview。
private val ink = Color(0xFF095C4D)
private val glass = Color(0xFFC9E5DA)
private val deep = Color(0xFF12372F)
private data class Track(val title: String, val artist: String, val duration: Int)
private val husn = Track("Husn", "Anuv Jain", 217)
private fun split(left: Boolean) = RoundedCornerShape(if (left) 28.dp else 6.dp, if (left) 6.dp else 28.dp, if (left) 6.dp else 28.dp, if (left) 28.dp else 6.dp)
@Composable private fun Key(icon: ImageVector, name: String, mod: Modifier, shape: Shape = CircleShape, bg: Color = glass, fg: Color = ink, size: Dp = 21.dp, click: () -> Unit) {
    Box(mod.clip(shape).background(bg).clickable(onClick = click), contentAlignment = Alignment.Center) { Icon(icon, name, Modifier.size(size), tint = fg) }
}
@Composable private fun Cover() {
    Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(17.dp)).background(Brush.verticalGradient(listOf(Color(0xFF466C60), Color(0xFF628276), deep)))) {
        Canvas(Modifier.fillMaxSize()) { scale(size.width / 100f, size.height / 100f, Offset.Zero) {
            fun poly(c: Color, vararg p: Float) { drawPath(Path().apply { moveTo(p[0],p[1]); for (i in 2 until p.size step 2) lineTo(p[i],p[i+1]); close() }, c) }
            val r = Random(31); drawRect(Brush.verticalGradient(listOf(Color(0xFF284D42),Color(0xFF527568),deep),68f,100f),Offset(0f,68f),Size(100f,32f))
            repeat(95) { val x=r.nextFloat()*100; val y=68+r.nextFloat()*32; drawLine(deep.copy(alpha=.21f),Offset(x,y),Offset(x+r.nextFloat()*18,y),.22f) }
            poly(deep,0f,53f,17f,50f,24f,55f,24f,70f,0f,70f); poly(Color(0xFF233F34),-3f,54f,16f,44f,28f,55f,25f,56f,16f,49f,2f,56f)
            poly(deep,86f,70f,89f,43f,85f,21f,72f,11f,77f,10f,90f,20f,98f,7f,101f,13f,94f,31f,93f,70f)
            repeat(76) { val right=it%3!=0; val x=if(right) 58+r.nextFloat()*49 else r.nextFloat()*20-5; val y=if(right) (x-65)*.32f+r.nextFloat()*13-5 else 22+r.nextFloat()*14; val a=2+r.nextFloat()*5; drawCircle(Brush.radialGradient(listOf(Color(0xFF759886),deep,Color(0xFF0C251F)),Offset(x-a*.45f,y-a*.6f),a*1.6f),a,Offset(x,y)) }
            drawOval(deep.copy(alpha=.52f),Offset(43f,79.7f),Size(17f,1.3f)); val coat=Color(0xFF263F34); val pink=Color(0xFFCD6488)
            poly(coat,48f,34f,52f,30f,55f,38f,54f,50f,56f,77f,53f,78f,50f,55f,49f,76f,47f,75f); drawOval(coat,Offset(47f,27.7f),Size(5f,7f))
            poly(pink,44f,59f,47f,60f,47f,72f,48f,80f,52f,81f,46f,81f,44f,72f); poly(Color(0xFFEC8CA9),47f,60f,50f,61f,48.5f,71f,48f,80f,46.6f,79f)
            poly(pink,46f,39f,50f,42f,48f,49f,48f,52f,52f,62f,46f,63f,40f,61f,44.5f,50f,43f,44f); drawOval(Color(0xFFA84B70),Offset(44.2f,34f),Size(5.2f,7f)); drawLine(Color(0xFFED91AA),Offset(45f,43f),Offset(50f,47f),1.7f); drawLine(pink,Offset(50f,47f),Offset(54f,39f),1.3f)
        } }
        Text("H U S N", Modifier.align(Alignment.TopCenter).padding(top=34.dp), color=glass, fontFamily=FontFamily.Serif, fontSize=16.sp, letterSpacing=3.sp)
        Text("A N U V   J A I N", Modifier.align(Alignment.BottomCenter).padding(bottom=14.dp), color=glass, fontFamily=FontFamily.Serif, fontSize=9.sp)
    }
}
@Composable fun NowPlayingPage() {
    var playing by rememberSaveable { mutableStateOf(true) }; var fav by rememberSaveable { mutableStateOf(false) }; var shuffle by rememberSaveable { mutableStateOf(false) }; var repeat by rememberSaveable { mutableStateOf(false) }; var seconds by rememberSaveable { mutableIntStateOf(4) }; var panel by rememberSaveable { mutableStateOf("") }
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF82C9B6),Color(0xFF98C6B4),Color(0xFF79BDAA)))).windowInsetsPadding(WindowInsets.safeDrawing), contentAlignment=Alignment.TopCenter) {
        Column(Modifier.widthIn(max=440.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=20.dp, vertical=12.dp), horizontalAlignment=Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) { Key(Icons.Default.KeyboardArrowDown,"收起",Modifier.size(38.dp)){ panel="Now Playing" }; Text("Now Playing",Modifier.weight(1f).padding(start=18.dp),color=ink,fontWeight=FontWeight.SemiBold,fontSize=16.sp); Key(Icons.Default.PhonelinkRing,"播放设备",Modifier.size(44.dp,38.dp),split(true)){panel="播放设备"}; Spacer(Modifier.width(4.dp)); Key(Icons.Default.QueueMusic,"播放队列",Modifier.size(44.dp,38.dp),split(false)){panel="播放队列"} }
            Spacer(Modifier.height(26.dp)); Cover(); Spacer(Modifier.height(27.dp))
            Row(verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(husn.title,color=ink,fontSize=24.sp,fontWeight=FontWeight.Bold); Text(husn.artist,color=ink,fontSize=18.sp) }; Key(Icons.Default.Lyrics,"歌词",Modifier.size(44.dp),split(true)){panel="歌词"}; Spacer(Modifier.width(3.dp)); Key(Icons.Default.MoreVert,"歌曲信息",Modifier.size(44.dp),split(false)){panel="歌曲信息"} }
            Spacer(Modifier.height(10.dp)); BoxWithConstraints(Modifier.fillMaxWidth().height(32.dp),contentAlignment=Alignment.CenterStart) { val f=seconds.toFloat()/husn.duration; Box(Modifier.fillMaxWidth().height(4.dp).background(ink.copy(alpha=.22f),CircleShape)); Box(Modifier.fillMaxWidth(f).height(4.dp).background(ink,CircleShape)); Box(Modifier.offset(x=(maxWidth-14.dp)*f).size(14.dp).background(ink,CircleShape)); Slider(f,{seconds=(it*husn.duration).toInt()},Modifier.fillMaxSize(),colors=SliderDefaults.colors(thumbColor=Color.Transparent,activeTrackColor=Color.Transparent,inactiveTrackColor=Color.Transparent)) }
            Box(Modifier.fillMaxWidth().height(29.dp),contentAlignment=Alignment.Center) { Text("%02d:%02d".format(seconds/60,seconds%60),Modifier.align(Alignment.CenterStart),color=ink,fontSize=13.sp); Text("HI-RES LOSSLESS",Modifier.background(ink.copy(alpha=.09f),CircleShape).padding(horizontal=9.dp,vertical=2.dp),color=ink,fontSize=11.sp,fontWeight=FontWeight.Medium); Text("03:37",Modifier.align(Alignment.CenterEnd),color=ink,fontSize=13.sp) }
            Spacer(Modifier.height(24.dp)); Row(Modifier.fillMaxWidth().padding(horizontal=10.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)) { val m=Modifier.weight(1f).height(72.dp); Key(Icons.Default.SkipPrevious,"上一首",m,bg=Color(0xFF146957),fg=Color.White,size=25.dp){seconds=0}; Key(if(playing) Icons.Default.Pause else Icons.Default.PlayArrow,"播放或暂停",m,RoundedCornerShape(23.dp),Color(0xFFACCEE2),Color(0xFF102B3B),32.dp){playing=!playing}; Key(Icons.Default.SkipNext,"下一首",m,bg=Color(0xFF146957),fg=Color.White,size=25.dp){seconds=0} }
            Spacer(Modifier.height(20.dp)); Row(Modifier.fillMaxWidth(.85f).height(59.dp).background(Color(0xFFDFEBE5),CircleShape).border(1.dp,Color.White.copy(alpha=.45f),CircleShape).padding(5.dp),horizontalArrangement=Arrangement.spacedBy(4.dp)) { val m=Modifier.weight(1f).fillMaxHeight(); val base=Color(0xFFCCDBD5); val dark=Color(0xFF172E26); Key(Icons.Default.Shuffle,"随机播放",m,split(true),if(shuffle) glass else base,dark){shuffle=!shuffle}; Key(Icons.Default.Repeat,"循环播放",m,RoundedCornerShape(6.dp),if(repeat) glass else base,dark){repeat=!repeat}; Key(if(fav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,"收藏",m,split(false),base,if(fav) ink else dark){fav=!fav} }
        }
    }
    if(panel.isNotEmpty()) AlertDialog(onDismissRequest={panel=""},title={Text(panel)},text={Text(when(panel){"歌词"->"暂无本地歌词"; "播放设备"->"本机扬声器"; else->"${husn.title} · ${husn.artist}   03:37"})},confirmButton={TextButton(onClick={panel=""}){Text("关闭")}})
}
@Preview(showBackground = true, showSystemUi = true)
@Composable private fun NowPlayingPreview() { MaterialTheme { NowPlayingPage() } }
```

1. **布局比例**：封面保持正方形，两侧留白 20.dp；时间栏的音质徽章相对整行居中，不受左右时间文本宽度影响。安全区由 `WindowInsets.safeDrawing` 处理，小屏可纵向滚动。
2. **控件轮廓**：上一首和下一首使用胶囊形，蓝色暂停键使用 23.dp 圆角；成对工具键采用外大内小的非对称圆角，底部三个分段共用浅色外框。
3. **色彩与封面**：背景和按钮颜色是基于截图的视觉近似值，并非原始设计色票。封面用确定性 Canvas 图形重建深绿树冠、水面、屋影及中央粉色人物，无需联网。代码依赖 Material 3 和 `material-icons-extended`，未在本地执行编译验证。