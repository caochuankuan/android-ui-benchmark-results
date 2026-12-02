地图以浅灰街区和白色道路作底，青绿色实线表示骑手已走过的路线，虚线表示剩余路程。状态卡把预计送达时刻与倒计时放在一起，骑手位置、四段进度条和送达状态由同一个模拟时钟驱动。骑手卡保留两个直接操作，餐品卡默认只展示餐品与实付金额，展开后可核对每项费用。

以下使用原生 `Activity` 和 ViewBinding，无需地图 SDK、网络权限或第三方 UI 库。工程前提：Kotlin Android Views 项目，`minSdk >= 23`，`namespace = "com.example.delivery"`，在 app 模块的 `android` 块中启用 `buildFeatures { viewBinding = true }`，并将 `MainActivity` 注册为启动 Activity。以下路径均相对于 `app/src/main/`；未在当前环境执行 Gradle 构建。

`res/values/colors.xml`
```xml
<resources>
    <color name="page">#F1F4F2</color><color name="ink">#182D29</color><color name="muted">#516760</color>
    <color name="route">#007961</color><color name="mint">#D9F3E9</color><color name="amber">#925000</color>
</resources>
```
`res/drawable/panel.xml`
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"><solid android:color="#FFFFFF"/><corners android:radius="8dp"/><stroke android:width="1dp" android:color="#DFE7E2"/><padding android:left="16dp" android:top="14dp" android:right="16dp" android:bottom="14dp"/></shape>
```
`res/values/styles_tracking.xml`
```xml
<resources>
    <style name="TrackingPanel"><item name="android:layout_width">match_parent</item><item name="android:layout_height">wrap_content</item><item name="android:layout_marginHorizontal">12dp</item><item name="android:layout_marginLeft">12dp</item><item name="android:layout_marginRight">12dp</item><item name="android:layout_marginTop">10dp</item><item name="android:orientation">vertical</item><item name="android:background">@drawable/panel</item></style>
</resources>
```
`res/layout/activity_main.xml`
```xml
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android" xmlns:tools="http://schemas.android.com/tools" android:id="@+id/page" android:layout_width="match_parent" android:layout_height="match_parent" android:background="@color/page" android:fillViewport="true" tools:context=".MainActivity">
 <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" android:paddingBottom="18dp">
  <TextView android:layout_width="match_parent" android:layout_height="wrap_content" android:padding="16dp" android:text="订单追踪" android:textStyle="bold" android:textSize="20sp" android:textColor="@color/ink"/>
  <com.example.delivery.RouteMap android:id="@+id/map" android:layout_width="match_parent" android:layout_height="214dp" android:contentDescription="配送地图：从禾间小厨房到锦园东门"/>
  <LinearLayout style="@style/TrackingPanel" android:id="@+id/status"><TextView android:id="@+id/headline" android:layout_width="match_parent" android:layout_height="wrap_content" android:text="骑手配送中" android:textSize="22sp" android:textStyle="bold" android:textColor="@color/ink"/><TextView android:id="@+id/eta" android:layout_width="match_parent" android:layout_height="wrap_content" android:paddingVertical="6dp" android:textColor="@color/route" android:textSize="18sp" tools:text="预计 12:38 送达　·　剩余 04:00"/></LinearLayout>
  <LinearLayout style="@style/TrackingPanel" android:id="@+id/rider" tools:minHeight="90dp"/>
  <LinearLayout style="@style/TrackingPanel" android:id="@+id/receipt" tools:minHeight="180dp"/>
 </LinearLayout>
</ScrollView>
```
`java/com/example/delivery/MainActivity.kt`（含自定义地图；餐品行由同一个绑定函数生成，不需要额外的 item XML）
```kotlin
package com.example.delivery
import android.app.*
import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.*
import android.util.AttributeSet
import android.view.*
import android.widget.*
import com.example.delivery.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

class MainActivity : Activity() {
 private lateinit var b: ActivityMainBinding; private val handler=Handler(Looper.getMainLooper()); private var end=0L; private var open=false; private var tip=0
 private val stages=listOf("已下单","商家备餐","配送中","已送达"); private val bars=mutableListOf<View>(); private val labels=mutableListOf<TextView>()
 private data class Dish(val tile:String,val name:String,val spec:String,val qty:Int,val cents:Int,val tint:Int)
 private val dishes=listOf(Dish("饭","照烧鸡腿饭","标准份 · 少汁",1,2490,0xFFF4E4C9.toInt()),Dish("蔬","时令炒青蔬","小份 · 清淡",1,980,0xFFDEEFDA.toInt()),Dish("汤","海带豆腐汤","单人份",2,600,0xFFDCEFF1.toInt()),Dish("茶","茉莉冷泡茶","350 mL · 无糖",1,800,0xFFF2E5D9.toInt()))
 private fun dp(n:Int)=(resources.displayMetrics.density*n).roundToInt()
 private fun box(c:Int)=GradientDrawable().apply{setColor(c);cornerRadius=dp(8).toFloat()}
 private fun text(s:String,size:Int,color:Int=R.color.ink)=TextView(this).apply{text=s;textSize=size.toFloat();setTextColor(getColor(color));gravity=Gravity.CENTER_VERTICAL}
 private fun row(parent:LinearLayout)=LinearLayout(this).also{it.gravity=Gravity.CENTER_VERTICAL;parent.addView(it)}
 private fun LinearLayout.flex(v:View){addView(v,LinearLayout.LayoutParams(0,-2,1f))}
 private fun action(s:String,f:()->Unit)=Button(this,null,android.R.attr.borderlessButtonStyle).apply{text=s;isAllCaps=false;minHeight=dp(48);setTextColor(getColor(R.color.route));setOnClickListener{f()}}
 private fun money(c:Int)=String.format(Locale.CHINA,"¥%d.%02d",c/100,c%100)
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);actionBar?.hide();b=ActivityMainBinding.inflate(layoutInflater);setContentView(b.root);b.root.setOnApplyWindowInsetsListener{v,i->v.setPadding(0,i.systemWindowInsetTop,0,i.systemWindowInsetBottom);i.consumeSystemWindowInsets()};window.statusBarColor=getColor(R.color.page);window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
 end=savedInstanceState?.getLong("end")?: (System.currentTimeMillis()+240000);open=savedInstanceState?.getBoolean("open")?:false;tip=savedInstanceState?.getInt("tip")?:0
 val progress=row(b.status);stages.forEach{val col=LinearLayout(this).apply{orientation=1;setPadding(dp(2),dp(8),dp(2),0)};progress.flex(col);val bar=View(this);bars.add(bar);col.addView(bar,-1,dp(4));val label=text(it,13);labels.add(label);col.addView(label)};rider();receipt()}
 private fun rider(){b.rider.removeAllViews();val r=row(b.rider);r.addView(text("周",20,R.color.route).apply{gravity=Gravity.CENTER;background=box(getColor(R.color.mint))},dp(46),dp(46));r.flex(text("   骑手 · 周远",17));r.addView(text(" ★ 4.98 ",14,R.color.amber).apply{background=box(0xFFFFEFCD.toInt())});val a=row(b.rider);a.flex(action("联系骑手"){AlertDialog.Builder(this).setTitle("联系周远").setItems(arrayOf("我在东门等您","到了请联系我")){_,i->Toast.makeText(this,if(i==0)"模拟消息已发送：我在东门等您" else "模拟消息已发送：到了请联系我",0).show()}.setNegativeButton("取消",null).show()});a.flex(action(if(tip==0)"打赏骑手" else "已打赏 ¥$tip"){if(tip==0)AlertDialog.Builder(this).setTitle("模拟打赏 · 不会扣款").setItems(arrayOf("¥2","¥5","¥8")){_,i->tip=listOf(2,5,8)[i];rider()}.setNegativeButton("取消",null).show() else Toast.makeText(this,"已模拟打赏 ¥$tip",0).show()})}
 private fun receipt(){val p=b.receipt;p.removeAllViews();p.addView(text("禾间小厨房",19).apply{setTypeface(null,Typeface.BOLD)});p.addView(text("锦园店   /   餐品明细",13,R.color.muted));for(d in dishes){val r=row(p);r.setPadding(0,dp(8),0,dp(8));r.addView(text(d.tile,18).apply{gravity=Gravity.CENTER;background=box(d.tint)},dp(42),dp(42));val col=LinearLayout(this).apply{orientation=1;setPadding(dp(10),0,dp(4),0)};r.flex(col);col.addView(text(d.name,16));col.addView(text("${d.spec}   ×${d.qty}",13,R.color.muted));r.addView(text(money(d.cents),15))};val sub=dishes.sumOf{it.qty*it.cents};fun line(k:String,v:String){val r=row(p);r.flex(text(k,14,R.color.muted));r.addView(text(v,15))};line("配送费",money(300));if(open){line("餐品小计",money(sub));line("包装费",money(200));line("店铺优惠","−"+money(500))};val r=row(p);r.flex(action(if(open)"收起明细 ▴" else "费用明细 ▾"){open=!open;receipt()});r.addView(text("实付 "+money(sub+300+200-500),18))}
 private val tick=object:Runnable{override fun run(){val ms=(end-System.currentTimeMillis()).coerceIn(0L,240000L);val sec=(ms+999)/1000;val done=ms==0L;b.map.fraction=1f-.62f*ms/240000f;b.headline.text=if(done)"订单已送达" else "骑手配送中";val time=SimpleDateFormat("HH:mm",Locale.CHINA).format(Date(end));b.eta.text=if(done)"$time 已送达锦园东门" else String.format(Locale.CHINA,"预计 %s 送达　·　剩余 %02d:%02d",time,sec/60,sec%60);bars.forEachIndexed{i,v->v.background=box(if(i<2||done)getColor(R.color.route) else if(i==2)0xFFEBAB49.toInt() else 0xFFDCE3DF.toInt());labels[i].setTextColor(getColor(if(i==(if(done)3 else 2))R.color.route else R.color.muted))};if(!done)handler.postDelayed(this,1000)}}
 override fun onStart(){super.onStart();tick.run()};override fun onStop(){handler.removeCallbacks(tick);super.onStop()};override fun onSaveInstanceState(outState:Bundle){super.onSaveInstanceState(outState);outState.putLong("end",end);outState.putBoolean("open",open);outState.putInt("tip",tip)}
}

class RouteMap(context:Context,attrs:AttributeSet?=null):View(context,attrs){
 var fraction=.38f;set(value){field=value;invalidate()};private val p=Paint(Paint.ANTI_ALIAS_FLAG);private val green=0xFF007961.toInt();private val path=Path().apply{moveTo(48f,153f);cubicTo(105f,160f,105f,76f,172f,96f);cubicTo(231f,114f,229f,44f,308f,56f)};private val measure=PathMeasure(path,false);private val segment=Path();private val pos=FloatArray(2)
 override fun onDraw(c:Canvas){super.onDraw(c);c.save();c.scale(width/360f,height/204f);c.drawColor(0xFFE6ECE7.toInt());p.style=Paint.Style.FILL;p.color=0xFFCBDFCD.toInt();c.drawRoundRect(125f,8f,204f,65f,10f,10f,p);p.color=0xFFBFDDE0.toInt();p.strokeWidth=20f;c.drawLine(248f,-10f,378f,214f,p);p.color=Color.WHITE;p.strokeWidth=6f;for(x in -80..400 step 52)c.drawLine(x.toFloat(),0f,x+70f,204f,p);for(y in 20..240 step 40)c.drawLine(0f,y.toFloat(),360f,y-28f,p)
 p.style=Paint.Style.STROKE;p.strokeCap=Paint.Cap.ROUND;p.strokeWidth=8f;c.drawPath(path,p);p.color=green;p.strokeWidth=3.5f;p.pathEffect=DashPathEffect(floatArrayOf(5f,6f),0f);c.drawPath(path,p);p.pathEffect=null;segment.reset();measure.getSegment(0f,measure.length*fraction,segment,true);c.drawPath(segment,p);p.style=Paint.Style.FILL
 fun pin(x:Float,y:Float,s:String){p.color=Color.WHITE;c.drawCircle(x,y,8f,p);p.color=green;c.drawCircle(x,y,5f,p);p.color=0xFF24403A.toInt();p.textAlign=Paint.Align.CENTER;p.textSize=13f;p.isFakeBoldText=true;c.drawText(s,x,y+24f,p)};pin(48f,153f,"禾间小厨房");pin(308f,56f,"锦园东门");measure.getPosTan(measure.length*fraction,pos,null);p.color=Color.WHITE;c.drawCircle(pos[0],pos[1],13f,p);p.color=green;c.drawCircle(pos[0],pos[1],10.5f,p);p.color=Color.WHITE;p.textSize=12f;c.drawText("骑",pos[0],pos[1]+4f,p);c.restore()}
}
```