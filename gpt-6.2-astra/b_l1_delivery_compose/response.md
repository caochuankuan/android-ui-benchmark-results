页面把“骑手在哪里”和“还要等多久”放在首屏：地图用青绿色实线表示已走路程、虚线表示剩余路程，倒计时与骑手位置共用同一个模拟时钟。下方用白底、细分隔线和 8 dp 圆角组织骑手信息与账单，费用默认只展示配送费和实付金额。联系骑手和打赏都有明确的本地反馈，不会拨号或产生真实扣款。以下单文件面向启用 Jetpack Compose 与 Material 3 的 Android 工程，未在当前环境运行编译验证。

```kotlin
package com.example.delivery

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import java.util.Locale

private val Ink=Color(0xFF192F32); private val Jade=Color(0xFF007A64); private val Dim=Color(0xFF566C70); private val Paper=Color(0xFFF2F5F4); private val Mint=Color(0xFFD8F3E8); private val Gold=Color(0xFFFFCF72)
private data class Dish(val name:String,val spec:String,val qty:Int,val cents:Int,val tint:Color)
private val dishes=listOf(Dish("炙烤鸡腿饭","照烧汁 · 标准份",1,2800,Color(0xFFC68750)),Dish("蒜香西兰花","清炒 · 少盐",1,900,Color(0xFF6FAA75)),Dish("温泉蛋","单枚装",2,350,Gold),Dish("桂花乌龙","冷泡 · 无糖",1,1200,Color(0xFFC29961)))
private fun cash(n:Int)=String.format(Locale.CHINA,"¥%.2f",n/100.0)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{DeliveryPage()}}}
@Composable private fun Label(s:String,size:Int=14,color:Color=Ink,bold:Boolean=false){Text(s,color=color,fontSize=size.sp,lineHeight=(size+6).sp,letterSpacing=0.sp,fontWeight=if(bold) FontWeight.Bold else FontWeight.Normal)}
@Composable private fun Panel(content:@Composable ColumnScope.()->Unit){Column(Modifier.fillMaxWidth().padding(horizontal=14.dp).background(Color.White,RoundedCornerShape(8.dp)).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)}
@Composable fun DeliveryPage(){
    val end= rememberSaveable { SystemClock.elapsedRealtime()+12*60_000L }; var left by remember{mutableStateOf(((end-SystemClock.elapsedRealtime()+999)/1000).coerceIn(0,720).toInt())}
    LaunchedEffect(end){while(true){left=((end-SystemClock.elapsedRealtime()+999)/1000).coerceIn(0,720).toInt();if(left==0) break;delay(250)}}
    MaterialTheme(colorScheme=lightColorScheme(primary=Jade)){Column(Modifier.fillMaxSize().background(Paper).safeDrawingPadding().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
        Row(Modifier.fillMaxWidth().padding(start=18.dp,end=18.dp,top=14.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Label("配送追踪",22,Ink,true);Label("午餐订单  /  0186",12,Dim)}
        RouteMap(1f-left/1200f);Panel{Label(if(left>0)"骑手配送中" else "订单已送达",20,Ink,true);Row(verticalAlignment=Alignment.CenterVertically){Label(if(left>0)"预计送达还需   " else "配送完成   ",14,Dim);Text(String.format(Locale.ROOT,"%02d:%02d",left/60,left%60),color=Jade,fontSize=30.sp,fontFamily=FontFamily.Monospace,fontWeight=FontWeight.Bold)}
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("已下单","商家备餐","配送中","已送达").forEachIndexed{i,s->Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)){Spacer(Modifier.fillMaxWidth().height(4.dp).background(if(i<2||left==0) Jade else if(i==2) Gold else Paper,CircleShape));Label(s,12,if(i==2&&left>0) Jade else Dim,i==2&&left>0)}}}}
        Rider();Bill();Spacer(Modifier.height(8.dp))
    }}
}
@Composable private fun RouteMap(progress:Float){
    val p by animateFloatAsState(progress,tween(850),label="骑手位置")
    Box(Modifier.fillMaxWidth().height(188.dp).background(Brush.linearGradient(listOf(Color(0xFFE7EFE4),Color(0xFFD6E8EB))))){
        Canvas(Modifier.fillMaxSize().semantics{contentDescription="配送地图，从青禾食堂前往栖园，骑手已行驶约 ${(p*100).toInt()}%"}){
            val w=size.width;val h=size.height;for(i in -2..9){val x=w*i/7;drawLine(Color.White.copy(alpha=.78f),Offset(x,-5f),Offset(x-w*.17f,h+5f),7.dp.toPx())};for(i in 0..4){val y=h*i/4;drawLine(Color.White.copy(alpha=.85f),Offset(0f,y),Offset(w,y-h*.13f),8.dp.toPx())}
            fun point(t:Float):Offset{val u=1-t;return Offset(w*(.14f*u*u*u+3*.45f*u*u*t+3*.55f*u*t*t+.86f*t*t*t),h*(.69f*u*u*u+3*.84f*u*u*t+3*.12f*u*t*t+.33f*t*t*t))}
            fun route(a:Float,b:Float)=Path().apply{val first=point(a);moveTo(first.x,first.y);for(i in 1..64){val v=point(a+(b-a)*i/64);lineTo(v.x,v.y)}}
            drawPath(route(0f,1f),Color.White,style=Stroke(8.dp.toPx(),cap=StrokeCap.Round));drawPath(route(p,1f),Dim,style=Stroke(3.dp.toPx(),pathEffect=PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(),4.dp.toPx()))));drawPath(route(0f,p),Jade,style=Stroke(4.dp.toPx(),cap=StrokeCap.Round))
            val paint=android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply{textAlign=android.graphics.Paint.Align.CENTER;textSize=12.sp.toPx();isFakeBoldText=true}
            for((t,s) in listOf(0f to "店",1f to "家",p to "骑")){val v=point(t);drawCircle(Color.White,15.dp.toPx(),v);drawCircle(if(s=="骑") Gold else Ink,12.dp.toPx(),v);paint.color=if(s=="骑") android.graphics.Color.BLACK else android.graphics.Color.WHITE;drawContext.canvas.nativeCanvas.drawText(s,v.x,v.y-(paint.ascent()+paint.descent())/2,paint)}
        };Box(Modifier.padding(12.dp).background(Color.White,RoundedCornerShape(4.dp)).padding(horizontal=8.dp,vertical=4.dp)){Label("模拟配送  ·  栖园街区",11,Jade,true)}
    }
}
@Composable private fun Rider(){var dialog by rememberSaveable{mutableStateOf("")};var sent by rememberSaveable{mutableStateOf(false)};var tipped by rememberSaveable{mutableStateOf(false)}
    Panel{Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){Box(Modifier.size(46.dp).background(Mint,CircleShape),contentAlignment=Alignment.Center){Label("陈",21,Jade,true)};Column(Modifier.weight(1f)){Label("陈师傅",17,Ink,true);Label("青禾专送 · 配送骑手",12,Dim)};Box(Modifier.background(Gold.copy(alpha=.35f),RoundedCornerShape(4.dp)).padding(6.dp)){Label("★ 4.98",13,Ink,true)}}
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){OutlinedButton(onClick={dialog="联系骑手"},modifier=Modifier.weight(1f)){Text(if(sent)"已发留言" else "联系骑手")};OutlinedButton(onClick={dialog="打赏骑手"},enabled=!tipped,modifier=Modifier.weight(1f)){Text(if(tipped)"已致谢" else "打赏骑手")}}}
    if(dialog!="") AlertDialog(onDismissRequest={dialog=""},title={Label(dialog,20,Ink,true)},text={Label(if(dialog=="联系骑手") "快捷留言：到楼下后请联系我。此消息仅在本地模拟发送。" else "向陈师傅送出 ¥2.00 心意。本次为模拟打赏，不会扣款。")},confirmButton={TextButton(onClick={if(dialog=="联系骑手") sent=true else tipped=true;dialog=""}){Text(if(dialog=="联系骑手") "发送留言" else "确认致谢")}},dismissButton={TextButton(onClick={dialog=""}){Text("取消")}})
}
@Composable private fun Amount(s:String,v:String,bold:Boolean=false){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Label(s,14,if(bold) Ink else Dim,bold);Label(v,if(bold) 19 else 14,Ink,bold)}}
@Composable private fun Bill(){var open by rememberSaveable{mutableStateOf(false)};val subtotal=dishes.sumOf{it.qty*it.cents};val delivery=300;val packing=200;val discount=500
    Panel{Label("青禾食堂 · 栖园店",18,Ink,true);dishes.forEachIndexed{i,d->Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){Canvas(Modifier.size(44.dp).clip(RoundedCornerShape(6.dp)).background(d.tint.copy(alpha=.17f))){val r=size.minDimension;drawCircle(Color.White,r*.37f);drawCircle(d.tint,r*.28f);for(j in 0..2){val a=Offset(r*(.35f+j*.14f),r*(if(j==1).43f else .55f));drawCircle(if(i==2) Color.White else Mint,r*.065f,a)}};Column(Modifier.weight(1f)){Label(d.name,15,Ink,true);Label(d.spec,12,Dim)};Label("×${d.qty}",12,Dim);Label(cash(d.cents),14)}};HorizontalDivider();Amount("配送费",cash(delivery));AnimatedVisibility(open){Column(verticalArrangement=Arrangement.spacedBy(6.dp)){Amount("商品小计",cash(subtotal));Amount("包装费",cash(packing));Amount("店铺优惠","−${cash(discount)}")}};Amount("实付",cash(subtotal+delivery+packing-discount),true);TextButton(onClick={open=!open},modifier=Modifier.align(Alignment.End)){Text(if(open)"收起费用明细  ▴" else "展开费用明细  ▾")}}
}
@Preview(showBackground = true, showSystemUi = true)
@Composable private fun DeliveryPreview(){DeliveryPage()}
```