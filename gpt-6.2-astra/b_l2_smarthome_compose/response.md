页面以雾白为底，顶部用深墨绿环境栏集中展示四项读数，让“当前室温”和设备卡片里的“空调目标温度”容易区分。四个场景共享一组设备预设，点选后同步更新所有控件；手动调整设备后，场景标记变为“自定义”。底部固定“一键休眠 / 恢复设备”操作，休眠时暂停窗帘并关闭其余设备，再次点击可恢复之前的组合。以下是面向 Android Studio **Empty Activity（Compose + Material 3）** 项目的单文件实现，使用本地 Mock 状态，未连接真实设备，也未在此环境运行构建。

```kotlin
package com.example.livingroom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import java.io.Serializable
import kotlin.math.roundToInt

private val Ink = Color(0xFF173B35); private val Jade = Color(0xFF176D59); private val Fog = Color(0xFFF3F5F2)
private val Mint = Color(0xFFBDE9D4); private val Muted = Color(0xFF536862); private val Corner = RoundedCornerShape(8.dp)
private data class Room(val light:Boolean, val lux:Int, val ac:Boolean, val temp:Int, val curtain:String, val air:Boolean, val speed:Int):Serializable
private val scenes = linkedMapOf("回家" to Room(true,75,true,24,"开",true,2), "观影" to Room(true,12,true,25,"合",true,1), "会客" to Room(true,95,true,23,"开",true,3), "睡眠" to Room(false,15,true,26,"合",true,1))
class MainActivity:ComponentActivity(){ override fun onCreate(savedInstanceState:Bundle?){ super.onCreate(savedInstanceState); setContent { LivingRoom() } } }

@Composable fun LivingRoom(){
    var r by rememberSaveable { mutableStateOf(scenes.getValue("回家")) }; var backup by rememberSaveable { mutableStateOf<Room?>(null) }
    val scene = scenes.entries.firstOrNull { it.value == r }?.key
    fun update(next:Room){ r=next; backup=null }
    MaterialTheme(colorScheme=lightColorScheme(primary=Jade,background=Fog,surface=Color.White,onSurface=Ink)){
        Column(Modifier.fillMaxSize().background(Fog).windowInsetsPadding(WindowInsets.safeDrawing)){
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(14.dp)){
                Column(Modifier.fillMaxWidth().background(Ink).padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                    Text("我的家  /  LIVING ROOM",color=Mint,fontSize=12.sp); Text("客厅控制中心",color=Color.White,fontSize=28.sp,fontWeight=FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){ listOf("24°C" to "室温","52%" to "相对湿度","优" to "PM2.5","04" to "在线设备").forEach { (v,k)-> Column { Text(v,color=Color.White,fontSize=23.sp); Text(k,color=Mint,fontSize=12.sp) } } }
                }
                Column(Modifier.fillMaxWidth().padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    Heading("快捷场景",scene ?: "自定义"); Choices(scenes.keys.toList(),scene){ update(scenes.getValue(it)) }; Heading("设备控制","04 台")
                    Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                        Tile("主灯","照明",Modifier.weight(1f)){ Power("主灯",r.light){ update(r.copy(light=it)) }; Text("亮度  ${r.lux}%"); Slider(r.lux.toFloat(),{ update(r.copy(lux=it.roundToInt())) },Modifier.semantics { contentDescription="主灯亮度" },enabled=r.light,valueRange=1f..100f) }
                        Tile("空调","气候",Modifier.weight(1f)){ Power("空调",r.ac){ update(r.copy(ac=it)) }; Text("目标  ${r.temp}°C"); Row { listOf(-1,1).forEach { d-> IconButton({ update(r.copy(temp=r.temp+d)) },Modifier.weight(1f).semantics { contentDescription=if(d<0)"降低目标温度" else "提高目标温度" },enabled=r.ac && r.temp+d in 16..30){ Text(if(d<0)"−" else "＋",fontSize=22.sp) } } } }
                    }
                    Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                        Tile("电动窗帘","遮光",Modifier.weight(1f)){ Text(when(r.curtain){"开"->"正在开启";"合"->"正在闭合";else->"已暂停"}); Choices(listOf("开","停","合"),r.curtain){ update(r.copy(curtain=it)) } }
                        Tile("空气净化器","空气",Modifier.weight(1f)){ Power("净化器",r.air){ update(r.copy(air=it)) }; Choices(listOf("低","中","高"),listOf("低","中","高")[r.speed-1],r.air){ update(r.copy(speed=listOf("低","中","高").indexOf(it)+1)) } }
                    }; Spacer(Modifier.height(4.dp))
                }
            }
            Surface(shadowElevation=3.dp){ Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){ Heading("全屋联控".replace("全屋","客厅"),""); Button(onClick={ val old=backup; if(old!=null) update(old) else { backup=r; r=r.copy(light=false,ac=false,air=false,curtain="停") } },shape=Corner){ Text(if(backup==null)"一键休眠" else "恢复设备") } } }
        }
    }
}
@Composable private fun Heading(title:String,detail:String){ Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){ Text(title,color=Ink,fontSize=18.sp,fontWeight=FontWeight.Bold); Text(detail,color=Muted,fontSize=12.sp) } }
@Composable private fun Tile(title:String,kind:String,modifier:Modifier,content:@Composable ColumnScope.()->Unit){ Surface(modifier,shape=Corner,border=BorderStroke(1.dp,Color(0xFFDCE4DF)),color=Color.White){ Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){ Text(kind,color=Jade,fontSize=12.sp); Text(title,color=Ink,fontSize=18.sp,fontWeight=FontWeight.SemiBold); content() } } }
@Composable private fun Power(name:String,on:Boolean,change:(Boolean)->Unit){ Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){ Text(if(on)"开启" else "关闭",color=Muted,fontSize=13.sp); Switch(on,change,Modifier.semantics { contentDescription="$name 开关" }) } }
@Composable private fun Choices(items:List<String>,selected:String?,enabled:Boolean=true,change:(String)->Unit){
    Row(Modifier.fillMaxWidth().selectableGroup(),horizontalArrangement=Arrangement.spacedBy(3.dp)){ items.forEach { item->
        val active=item==selected; val bg by animateColorAsState(if(!enabled) Fog else if(active) Jade else Color(0xFFE6EDE8),label="选项底色")
        Surface(Modifier.weight(1f),shape=Corner,color=bg){ Box(Modifier.selectable(active,enabled=enabled,role=Role.RadioButton){ change(item) }.heightIn(min=48.dp),contentAlignment=Alignment.Center){ Text(item,color=if(enabled && active) Color.White else Muted,fontWeight=if(active) FontWeight.Bold else FontWeight.Normal,fontSize=14.sp) } }
    } }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable private fun LivingRoomPreview(){ LivingRoom() }
```