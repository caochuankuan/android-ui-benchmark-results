```kotlin
package com.example.uireplica

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import kotlin.math.*

private val bg = Color(0xFFFCF8FD)
private val panel = Color(0xFFF5EEF6)
private val purple = Color(0xFF794582)
private val track = Color(0xFFE7DEE8)
private val ink = Color(0xFF201822)
private val presets = linkedMapOf("FLAT" to listOf(0,0,0,0,0), "ROCK" to listOf(5,3,-2,2,4), "POP" to listOf(-1,2,4,5,5), "HIP HOP" to listOf(6,4,1,-1,2), "JAZZ" to listOf(3,2,-1,2,3))
private val frequencies = listOf("31Hz","62Hz","125Hz","250Hz","500Hz")
private fun Modifier.pill(color: Color) = clip(CircleShape).background(color)
@Composable private fun Label(s: String, n: Int, bold: Boolean = false, color: Color = ink) =
    BasicText(s, style = TextStyle(color = color, fontSize = n.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium))

@Composable
fun EqualizerScreen(onBack: () -> Unit = {}) {
    var preset by rememberSaveable { mutableStateOf("POP") }; var power by rememberSaveable { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().background(bg).safeDrawingPadding().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().height(47.dp).background(Color(0xFFEDE3ED)).padding(start=15.dp,end=14.dp,bottom=6.dp), verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(32.dp).pill(panel).clickable(onClick=onBack), contentAlignment=Alignment.Center) { Image(rememberVectorPainter(Icons.Filled.ArrowBack),"返回",Modifier.size(18.dp),colorFilter=ColorFilter.tint(ink)) }
            Spacer(Modifier.width(12.dp)); Label("Equalizer",19,true); Spacer(Modifier.weight(1f))
            Box(Modifier.size(32.dp).pill(panel), contentAlignment=Alignment.Center) { Canvas(Modifier.size(16.dp)) { listOf(.2f,.56f,1f,.64f,.25f).forEachIndexed { i,h -> val x=size.width*(i+0.5f)/5; drawLine(ink,Offset(x,center.y*(1-h)),Offset(x,center.y*(1+h)),1.5.dp.toPx(),StrokeCap.Round) } } }
            Spacer(Modifier.width(15.dp))
            Box(Modifier.size(32.dp).pill(if(power) purple else track).clickable { power=!power }.semantics { contentDescription="均衡器电源"; stateDescription=if(power) "开启" else "关闭" },contentAlignment=Alignment.Center) { Canvas(Modifier.size(15.dp)) { val c=if(power) Color.White else ink; drawArc(c,-52f,284f,false,Offset(size.width*.1f,size.height*.12f),Size(size.width*.8f,size.height*.8f),style=Stroke(1.6.dp.toPx(),cap=StrokeCap.Round)); drawLine(c,Offset(center.x,0f),Offset(center.x,center.y),1.6.dp.toPx(),StrokeCap.Round) } }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).height(53.dp),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically) { presets.keys.forEach { p -> Box(Modifier.height(37.dp).widthIn(min=62.dp).pill(if(p==preset) purple else Color.White).clickable { preset=p }.padding(horizontal=11.dp),contentAlignment=Alignment.Center) { Label(p,14,p==preset,if(p==preset) Color.White else ink) } } }
        Column(Modifier.fillMaxWidth().padding(horizontal=15.dp).background(panel,RoundedCornerShape(19.dp)).padding(top=16.dp,bottom=16.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            Box(Modifier.height(30.dp).pill(Color(0xFFE6D8E9)).padding(horizontal=14.dp),contentAlignment=Alignment.Center) { Label(preset,14,true) }
            Spacer(Modifier.height(11.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal=9.dp)) { presets.getValue(preset).forEachIndexed { i,v -> Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) {
                Box(Modifier.size(30.dp).pill(Color(0xFFF6D4FA)),contentAlignment=Alignment.Center) { Label(if(v>0) "+$v" else "$v",10) }
                Spacer(Modifier.height(6.dp))
                Box(Modifier.size(31.dp,154.dp).pill(track),contentAlignment=Alignment.BottomCenter) { Box(Modifier.fillMaxWidth().height((93+v*4.4f).dp).pill(if(power) purple else Color.Gray).padding(top=8.dp),contentAlignment=Alignment.TopCenter) { Canvas(Modifier.size(16.dp)) { val path=Path(); for(j in 0..96) { val a=j*PI/48; val r=center.x*(.88+.1*cos(9*a)); val x=center.x+(r*cos(a)).toFloat(); val y=center.y+(r*sin(a)).toFloat(); if(j==0) path.moveTo(x,y) else path.lineTo(x,y) }; path.close(); drawPath(path,Color.White) } } }
                Spacer(Modifier.height(5.dp)); Label(frequencies[i],10)
            } } }
            Spacer(Modifier.height(15.dp)); Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) { Spacer(Modifier.size(8.dp).pill(purple)); Spacer(Modifier.size(6.dp).pill(track)) }
        }
        Spacer(Modifier.height(11.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal=14.dp),horizontalArrangement=Arrangement.spacedBy(10.dp)) { listOf("Bass Boost","Virtualizer","Loudness").forEachIndexed { i,name -> Effect(name,i==0) } }
    }
}

@Composable private fun Effect(name:String, initial:Boolean) {
    var on by rememberSaveable { mutableStateOf(initial) }; val value=if(on) 29 else 0
    Column(Modifier.width(115.dp).height(164.dp).background(panel,RoundedCornerShape(18.dp)),horizontalAlignment=Alignment.CenterHorizontally) {
        Box(Modifier.size(110.dp,106.dp),contentAlignment=Alignment.Center) {
            Canvas(Modifier.size(87.dp).offset(y=2.dp)) { val r=center.x; drawArc(track,135f,270f,false,Offset.Zero,size,style=Stroke(3.dp.toPx(),cap=StrokeCap.Round))
                val path=Path(); var end=Offset.Zero; for(j in 0..90) { val t=j/90f; val a=(135+270*value*t/100)*PI/180; val radius=r+if(on) sin(t*PI*8)*2.dp.toPx() else 0.0; end=Offset(center.x+(radius*cos(a)).toFloat(),center.y+(radius*sin(a)).toFloat()); if(j==0) path.moveTo(end.x,end.y) else path.lineTo(end.x,end.y) }; drawPath(path,purple,style=Stroke(3.dp.toPx(),cap=StrokeCap.Round)); drawCircle(if(on) purple else Color(0xFF493F4B),6.dp.toPx(),end) }
            Label("$value%",16)
        }
        Box(Modifier.size(32.dp,20.dp).pill(if(on) purple else track).border(1.dp,if(on) purple else Color.DarkGray,CircleShape).clickable(role=Role.Switch) { on=!on }.semantics { contentDescription=name; stateDescription=if(on) "开启" else "关闭" }.padding(horizontal=4.dp),contentAlignment=if(on) Alignment.CenterEnd else Alignment.CenterStart) { Spacer(Modifier.size(if(on) 14.dp else 10.dp).pill(if(on) Color.White else Color.Gray)) }
        Spacer(Modifier.height(11.dp)); Label(name,14)
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 341, heightDp = 640)
@Composable private fun EqualizerPreview() = EqualizerScreen()
```

1. **布局**：以 341 dp 宽作为截图的复刻基准。五个频段等宽排列，底部效果卡固定宽 115 dp、间隔 10 dp，保留第三张卡只露出一部分的构图。页面避开系统栏，预设栏和效果栏可独立横向滚动。
2. **色彩与层次**：按截图近似匹配页面底色 `#FCF8FD`、面板色 `#F5EEF6` 和主紫色 `#794582`。面板用色差分层，不额外添加截图中不明显的阴影或渐变。
3. **控件轮廓**：默认 `POP` 显示 `−1、+2、+4、+5、+5`。Canvas 绘制推子上的白色波瓣旋钮和效果表盘，Bass Boost 的波浪段沿圆弧延伸至 29% 端点。