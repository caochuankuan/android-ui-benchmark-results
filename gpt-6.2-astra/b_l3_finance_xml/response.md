页面以白底、墨绿资产卡和细分隔线组织信息，让用户先读余额，再看收益变化和持仓明细。收益采用国内常见的红涨绿跌，同时保留正负号；资产类别另外使用青绿、琥珀和蓝色，避免与涨跌混淆。折线图展示每日收益而非资产余额，环形图则由持仓实时汇总，因此模拟转入、转出后，总额、占比和金额排序会一起更新。

**项目约定**  
以下路径相对于 `app/src/main/`。使用 Kotlin Android Views 项目，`namespace` 为 `com.example.wealth`，`minSdk` 至少为 23，在模块的 `build.gradle.kts` 的 `android` 块中启用 `buildFeatures { viewBinding = true }`。实现只依赖 Android SDK；快捷入口为本地模拟操作，不涉及真实交易。

`res/values/colors.xml`
```xml
<resources>
    <color name="ink">#182D29</color><color name="muted">#586D68</color>
    <color name="brand">#12564C</color><color name="mint">#B9EFE0</color>
    <color name="gain">#AA383C</color><color name="loss">#137257</color>
    <color name="cash">#258578</color><color name="bond">#BC812B</color><color name="equity">#5877BC</color>
</resources>
```

`res/drawable/asset_panel.xml`
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"><solid android:color="@color/brand"/><corners android:radius="8dp"/></shape>
```

`res/drawable/ic_eye.xml`
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="@android:color/transparent" android:strokeColor="#FFFFFF" android:strokeWidth="1.7" android:pathData="M2,12Q6,5 12,5Q18,5 22,12Q18,19 12,19Q6,19 2,12ZM15,12A3,3 0,1 1,9 12A3,3 0,1 1,15 12Z"/>
</vector>
```

`res/layout/activity_main.xml`
```xml
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android" xmlns:tools="http://schemas.android.com/tools" android:layout_width="match_parent" android:layout_height="match_parent" android:background="#FFFFFF" android:fillViewport="true" tools:context=".MainActivity">
 <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" android:padding="20dp">
  <TextView android:layout_width="match_parent" android:layout_height="wrap_content" android:text="个人资产" android:textSize="26sp" android:textStyle="bold" android:textColor="@color/ink"/>
  <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="16dp" android:orientation="vertical" android:padding="16dp" android:background="@drawable/asset_panel">
   <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:gravity="center_vertical">
    <TextView android:layout_width="0dp" android:layout_weight="1" android:layout_height="wrap_content" android:text="总资产（元）" android:textColor="@color/mint"/>
    <ImageButton android:id="@+id/eye" android:layout_width="48dp" android:layout_height="48dp" android:src="@drawable/ic_eye" android:background="?android:attr/selectableItemBackgroundBorderless" android:contentDescription="隐藏金额"/>
   </LinearLayout>
   <TextView android:id="@+id/total" android:layout_width="match_parent" android:layout_height="wrap_content" android:textSize="32sp" android:textColor="#FFFFFF" android:fontFamily="sans-serif-medium" tools:text="128,600.00"/>
   <LinearLayout android:id="@+id/metrics" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="16dp"/>
  </LinearLayout>
  <LinearLayout android:id="@+id/actions" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="8dp"/>
  <LinearLayout android:id="@+id/body" android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical"/>
 </LinearLayout>
</ScrollView>
```

`java/com/example/wealth/MainActivity.kt`
```kotlin
package com.example.wealth

import android.app.*
import android.os.Bundle
import android.graphics.*
import android.content.Context
import android.view.*
import android.widget.*
import com.example.wealth.databinding.ActivityMainBinding
import java.util.Locale
import kotlin.math.*

class MainActivity : Activity() {
    private lateinit var b: ActivityMainBinding
    private data class Fund(val name:String,val risk:String,val group:Int,val amount:Double,val daily:Double,val cost:Double)
    private val base=listOf(Fund("零钱宝 · 货币基金","R1",0,21600.0,1.08,21560.0),Fund("安盈 · 短债组合","R2",1,52000.0,8.52,51000.0),Fund("沪深 300 · 指数基金","R3",2,35000.0,105.30,32000.0),Fund("成长精选 · 混合基金","R4",2,20000.0,-32.40,20700.0))
    private var flow=0.0; private var hidden=false; private var month=false; private var byGain=false; private var plan=false
    private val history= listOf(32.0,48.6,22.0,-14.5,38.2,56.0,42.4,68.3,52.1,43.0,-21.5,35.8,61.2,70.0,46.6,58.4,75.2,51.0,34.8,-12.0,45.0,62.2,73.6,46.3,58.0,-18.4,34.8,68.2,54.1,82.5)
    private fun dp(n:Int)=(n*resources.displayMetrics.density).roundToInt()
    private fun fmt(n:Double,signed:Boolean=false)=String.format(Locale.US,if(signed) "%+,.2f" else "%,.2f",n)
    private fun value(n:Double,signed:Boolean=false)=if(hidden) "****" else fmt(n,signed)
    private fun text(s:String,size:Int,color:Int)=TextView(this).apply{text=s;textSize=size.toFloat();setTextColor(getColor(color));gravity=Gravity.CENTER_VERTICAL}
    private fun LinearLayout.cell(v:View){addView(v,LinearLayout.LayoutParams(0,-2,1f))}
    private fun title(s:String){b.body.addView(text(s,20,R.color.ink).apply{setTypeface(null,Typeface.BOLD);setPadding(0,dp(22),0,dp(8))})}
    private fun bar(parent:LinearLayout,labels:List<String>,selected:Int=-1,click:(Int)->Unit){val row=LinearLayout(this);parent.addView(row);labels.forEachIndexed{i,s->row.cell(Button(this,null,android.R.attr.borderlessButtonStyle).apply{text=s;textSize=14f;minWidth=0;minimumWidth=0;setPadding(0,dp(4),0,dp(4));setTextColor(getColor(if(i==selected) R.color.brand else R.color.muted));isSelected=i==selected;if(isSelected)setTypeface(null,Typeface.BOLD);setOnClickListener{click(i)}})}}
    override fun onCreate(state:Bundle?){super.onCreate(state);actionBar?.hide();flow=state?.getDouble("flow")?:0.0;hidden=state?.getBoolean("hidden")==true;month=state?.getBoolean("month")==true;byGain=state?.getBoolean("gain")==true;plan=state?.getBoolean("plan")==true;b=ActivityMainBinding.inflate(layoutInflater);setContentView(b.root);b.root.setOnApplyWindowInsetsListener{v,i->v.setPadding(i.systemWindowInsetLeft,i.systemWindowInsetTop,i.systemWindowInsetRight,i.systemWindowInsetBottom);i};b.eye.setOnClickListener{hidden=!hidden;render()};render()}
    override fun onSaveInstanceState(s:Bundle){super.onSaveInstanceState(s);s.putDouble("flow",flow);s.putBoolean("hidden",hidden);s.putBoolean("month",month);s.putBoolean("gain",byGain);s.putBoolean("plan",plan)}
    private fun render(){val funds=base.mapIndexed{i,f->if(i==0)f.copy(amount=f.amount+flow,cost=f.cost+flow) else f};val total=funds.sumOf{it.amount};val cost=funds.sumOf{it.cost};b.total.text=value(total);b.eye.alpha=if(hidden) .55f else 1f;b.eye.contentDescription=if(hidden)"显示金额" else "隐藏金额";listOf(b.metrics,b.actions,b.body).forEach{it.removeAllViews()}
        listOf("昨日收益（元）" to funds.sumOf{it.daily},"累计收益率" to (100*(total-cost)/cost)).forEachIndexed{i,(label,n)->val col=LinearLayout(this);col.orientation=1;b.metrics.cell(col);col.addView(text(label,12,R.color.mint));col.addView(text(value(n,true)+if(i==1&&!hidden)"%" else "",18,R.color.mint).apply{if(!hidden&&n>0)setTextColor(0xffffb9ad.toInt())})}
        bar(b.actions,listOf("↓\n转入","↑\n转出","↻\n定投计划","≡\n收益账单")){action(it,funds)}
        title("收益走势");bar(b.body,listOf("近 7 日","近 1 月"),if(month)1 else 0){month=it==1;render()};val days=history.takeLast(if(month)30 else 7);b.body.addView(Plot(this,days,false,hidden),-1,dp(142));b.body.addView(text(if(month)"06.01  至  06.30    ·    每日收益（元）" else "06.24  至  06.30    ·    每日收益（元）",12,R.color.muted))
        title("资产分布");val sums=(0..2).map{g->funds.filter{it.group==g}.sumOf{it.amount}};val row=LinearLayout(this);row.gravity=Gravity.CENTER_VERTICAL;b.body.addView(row);row.addView(Plot(this,sums,true,hidden),dp(106),dp(106));val legend=LinearLayout(this);legend.orientation=1;legend.setPadding(dp(18),0,0,0);row.cell(legend);listOf("现金","固收","权益").forEachIndexed{i,s->legend.addView(text("●  $s     "+if(hidden)"****" else String.format(Locale.US,"%.1f%%",100*sums[i]/total),15,palette[i]))}
        title("我的持仓");bar(b.body,listOf("持有金额 ↓","日收益 ↓"),if(byGain)1 else 0){byGain=it==1;render()};funds.sortedByDescending{if(byGain)it.daily else it.amount}.forEach{f->b.body.addView(View(this).apply{setBackgroundColor(0xffdce6e2.toInt())},-1,dp(1));b.body.addView(text("${f.name}    ${f.risk}",16,R.color.ink).apply{setPadding(0,dp(12),0,dp(4));setTypeface(null,Typeface.BOLD)});b.body.addView(text("持有金额    ¥ ${value(f.amount)}",15,R.color.ink));val rate=if(f.amount>0)100*(f.amount-f.cost)/f.cost else 0.0;b.body.addView(text("日收益  ${value(f.daily,true)} 元",13,sign(f.daily)));b.body.addView(text("持有收益率  ${value(rate,true)}${if(hidden)"" else "%"}",13,sign(rate)).apply{setPadding(0,0,0,dp(12))})}}
    private fun sign(n:Double)=if(hidden||n==0.0)R.color.muted else if(n>0)R.color.gain else R.color.loss
    private fun action(i:Int,f:List<Fund>){val d=AlertDialog.Builder(this);when(i){0,1->{val add=i==0;d.setTitle(if(add)"模拟转入零钱宝" else "模拟转出零钱宝");d.setItems(arrayOf("100 元","500 元","1,000 元")){_,k->val n=listOf(100.0,500.0,1000.0)[k];if(!add&&n>f.first().amount)Toast.makeText(this,"可转出余额不足",Toast.LENGTH_SHORT).show() else {flow+=if(add)n else -n;render()}}};2->d.setTitle("沪深 300 定投计划").setMessage("每月 1 日 · 500 元\n状态："+if(plan)"已开启" else "未开启").setPositiveButton(if(plan)"暂停计划" else "开启计划"){_,_->plan=!plan;render()};3->d.setTitle("06.30 收益账单").setMessage(f.joinToString("\n\n"){"${it.name}   ${value(it.daily,true)} 元"})};d.setNegativeButton("关闭",null).show()}
}

private val palette=intArrayOf(R.color.cash,R.color.bond,R.color.equity)
private class Plot(c:Context,val data:List<Double>,val ring:Boolean,val masked:Boolean):View(c){
    private val p=Paint(Paint.ANTI_ALIAS_FLAG);private val density=resources.displayMetrics.density
    init{contentDescription=if(masked)"图表已隐藏" else if(ring)"资产分布，比例见右侧图例" else "每日收益，最低 ${data.minOrNull()} 元，最高 ${data.maxOrNull()} 元"}
    override fun onDraw(c:Canvas){val w=width.toFloat();val h=height.toFloat();val u=density;p.reset();p.isAntiAlias=true;if(masked){p.color=context.getColor(R.color.muted);p.textSize=14*resources.displayMetrics.scaledDensity;p.textAlign=Paint.Align.CENTER;c.drawText("已隐藏",w/2,h/2,p);return}
        if(ring){val r=min(w,h)*.38f;val box=RectF(w/2-r,h/2-r,w/2+r,h/2+r);p.style=Paint.Style.STROKE;p.strokeWidth=12*u;var start=-90f;data.forEachIndexed{i,v->val sweep=(360*v/data.sum()).toFloat();p.color=context.getColor(palette[i]);if(sweep>0)c.drawArc(box,start+min(1f,sweep/4),max(sweep-2f,sweep/2),false,p);start+=sweep};return}
        val top=14*u;val bottom=h-12*u;val left=40*u;val right=w-5*u;val hi=ceil(data.maxOrNull()!!/25)*25;val lo=floor(data.minOrNull()!!/25)*25;fun y(v:Double)=(bottom-(v-lo)/(hi-lo)*(bottom-top)).toFloat()
        listOf(hi,0.0,lo).forEach{v->p.color=0xffdce6e2.toInt();c.drawLine(left,y(v),right,y(v),p);p.color=context.getColor(R.color.muted);p.textSize=10*resources.displayMetrics.scaledDensity;c.drawText(v.toInt().toString(),0f,y(v)+3*u,p)}
        val line=Path();data.forEachIndexed{i,v->val x=left+(right-left)*i/data.lastIndex;if(i==0)line.moveTo(x,y(v)) else line.lineTo(x,y(v))};val fill=Path(line);fill.lineTo(right,bottom);fill.lineTo(left,bottom);fill.close();p.shader=LinearGradient(0f,top,0f,bottom,0x55258578,0x03258578,Shader.TileMode.CLAMP);c.drawPath(fill,p);p.shader=null;p.color=context.getColor(R.color.cash);p.style=Paint.Style.STROKE;p.strokeWidth=2*u;p.strokeJoin=Paint.Join.ROUND;c.drawPath(line,p);p.style=Paint.Style.FILL;c.drawCircle(right,y(data.last()),3*u,p)}
}
```

列表只有四项，直接由 `ViewBinding` 容器生成，没有额外的 item 布局。XML 预览可查看资产卡；图表、入口和持仓在 Activity 运行后生成。当前未执行 Gradle 编译或设备预览。