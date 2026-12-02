页面用墨绿色环境栏突出温度，把湿度、空气质量和在线数放在同一视线内；下方以浅灰底和白色双列卡片承载设备控件。四个场景共用一组设备状态，点选即应用整套预设，手动调节后则解除场景高亮。底部固定“一键全关”，同时显示运行数，让用户能区分“设备在线”和“设备正在运行”。

以下基于 Android Studio 的 **Empty Views Activity** 项目，`namespace` 为 `com.example.livingroom`，`minSdk` 为 23 或更高，无需第三方 UI 库。在模块的 `build.gradle.kts` 的 `android` 块中启用 `buildFeatures { viewBinding = true }`，保留模板中指向 `.MainActivity` 的启动入口。以下路径均相对于 `app/src/main/`；当前未运行 Gradle 或模拟器验证。

`res/values/colors.xml`
```xml
<resources>
    <color name="room_bg">#F1F4F2</color><color name="ink">#182C27</color><color name="muted">#51665F</color><color name="pine">#174C40</color><color name="mint">#B9ECD5</color><color name="paper">#FFFFFF</color><color name="edge">#D5DFDA</color>
</resources>
```

`res/drawable/device_surface.xml`
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android"><solid android:color="@color/paper"/><stroke android:width="1dp" android:color="@color/edge"/><corners android:radius="8dp"/></shape>
```

`res/drawable/scene_surface.xml`
```xml
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true"><shape><solid android:color="@color/mint"/><stroke android:width="2dp" android:color="@color/pine"/><corners android:radius="8dp"/></shape></item>
    <item android:drawable="@drawable/device_surface"/>
</selector>
```

`res/layout/activity_main.xml`
```xml
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android" xmlns:tools="http://schemas.android.com/tools" android:id="@+id/page" android:layout_width="match_parent" android:layout_height="match_parent" android:orientation="vertical" android:background="@color/room_bg" tools:context=".MainActivity">
    <ScrollView android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1" android:fillViewport="true"><LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical">
        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:background="@color/pine" android:padding="20dp" android:orientation="vertical">
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="客厅控制中心" android:textColor="@color/paper" android:textSize="22sp" android:textStyle="bold"/>
            <TextView android:id="@+id/climate" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="12dp" android:textColor="@color/paper" android:textSize="38sp" android:text="24°C"/>
            <TextView android:id="@+id/metrics" android:layout_width="match_parent" android:layout_height="wrap_content" android:textColor="@color/mint" android:textSize="14sp" android:text="湿度 52%　·　PM2.5 优　·　4 台在线"/>
        </LinearLayout>
        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:padding="16dp" android:orientation="vertical">
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="快捷场景" android:textSize="18sp" android:textStyle="bold" android:textColor="@color/ink"/>
            <HorizontalScrollView android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:scrollbars="none" android:fillViewport="true"><LinearLayout android:id="@+id/scenes" android:layout_width="wrap_content" android:layout_height="wrap_content"/></HorizontalScrollView>
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="20dp" android:layout_marginBottom="8dp" android:text="设备控制" android:textSize="18sp" android:textStyle="bold" android:textColor="@color/ink"/>
            <LinearLayout android:id="@+id/grid" android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" tools:minHeight="300dp"/>
        </LinearLayout>
    </LinearLayout></ScrollView>
    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:background="@color/paper" android:gravity="center_vertical" android:paddingHorizontal="16dp" android:paddingTop="6dp" android:paddingBottom="6dp">
        <TextView android:id="@+id/running" android:layout_width="0dp" android:layout_weight="1" android:layout_height="wrap_content" android:textColor="@color/ink" android:textStyle="bold" tools:text="3 台运行中"/><Button android:id="@+id/allOff" android:layout_width="wrap_content" android:layout_height="wrap_content" android:minHeight="48dp" android:text="一键全关" android:textColor="@color/paper" android:backgroundTint="@color/pine"/>
    </LinearLayout>
</LinearLayout>
```

`res/layout/item_device.xml`
```xml
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android" xmlns:tools="http://schemas.android.com/tools" android:layout_width="match_parent" android:layout_height="wrap_content" android:minHeight="160dp" android:padding="10dp" android:orientation="vertical" android:background="@drawable/device_surface">
    <TextView android:id="@+id/category" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textColor="@color/muted" android:textSize="12sp" tools:text="01 / 照明"/>
    <Switch android:id="@+id/power" android:layout_width="match_parent" android:layout_height="wrap_content" android:minHeight="48dp" android:textColor="@color/ink" android:textStyle="bold" android:textSize="16sp" tools:text="主灯"/>
    <TextView android:id="@+id/value" android:layout_width="match_parent" android:layout_height="wrap_content" android:textColor="@color/pine" android:textSize="15sp" tools:text="亮度 75%"/>
    <LinearLayout android:id="@+id/controls" android:layout_width="match_parent" android:layout_height="wrap_content" android:gravity="center_vertical"/>
</LinearLayout>
```

`java/com/example/livingroom/MainActivity.kt`
```kotlin
package com.example.livingroom

import android.app.Activity
import android.os.Bundle
import android.content.res.ColorStateList
import android.view.View
import android.widget.*
import com.example.livingroom.databinding.ActivityMainBinding
import com.example.livingroom.databinding.ItemDeviceBinding

class MainActivity : Activity() {
    private lateinit var b: ActivityMainBinding
    private val cards = mutableListOf<ItemDeviceBinding>()
    private val names = listOf("回家","观影","会客","睡眠")
    // 主灯电源、亮度、空调电源、目标温度、窗帘指令、净化器电源、档位
    private val presets = listOf(intArrayOf(1,75,1,24,0,1,2), intArrayOf(1,15,1,23,1,1,1), intArrayOf(1,100,1,22,0,1,3), intArrayOf(0,20,1,26,1,1,1))
    private var scene = 0; private var s = presets.first().clone()
    private lateinit var slider: SeekBar
    private fun dp(n:Int) = (resources.displayMetrics.density*n+0.5f).toInt()
    private fun button(row:LinearLayout,label:String,desc:String=label,action:()->Unit):Button = Button(this).apply {
        text=label; contentDescription=desc; minWidth=0; minimumWidth=0; minHeight=dp(48); setPadding(0,0,0,0); textSize=15f; setTextColor(getColor(R.color.ink)); setOnClickListener { action() }; row.addView(this,LinearLayout.LayoutParams(0,-2,1f))
    }
    private fun change(i:Int,v:Int){ s[i]=v; scene=-1; render() }
    override fun onCreate(savedInstanceState:Bundle?){ super.onCreate(savedInstanceState); actionBar?.hide(); b=ActivityMainBinding.inflate(layoutInflater); setContentView(b.root)
        b.root.setOnApplyWindowInsetsListener { v,i -> v.setPadding(i.systemWindowInsetLeft,i.systemWindowInsetTop,i.systemWindowInsetRight,i.systemWindowInsetBottom); i }; b.root.requestApplyInsets()
        scene=savedInstanceState?.getInt("scene") ?: 0; s=savedInstanceState?.getIntArray("devices") ?: s
        names.forEachIndexed { i,name -> button(b.scenes,name){ scene=i; s=presets[i].clone(); render() }.apply { backgroundTintList=null; setBackgroundResource(R.drawable.scene_surface); layoutParams=LinearLayout.LayoutParams(dp(68),dp(48),1f).apply { marginEnd=if(i==3) 0 else dp(6) } } }
        val titles=listOf("主灯","空调","电动窗帘","净化器"); val labels=listOf("01 / 照明","02 / 温控","03 / 遮阳","04 / 空气")
        repeat(2){ r -> val row=LinearLayout(this); b.grid.addView(row,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(8) })
            repeat(2){ c -> val i=r*2+c; val d=ItemDeviceBinding.inflate(layoutInflater,row,false); cards.add(d); row.addView(d.root,LinearLayout.LayoutParams(0,-1,1f).apply { if(c==1) marginStart=dp(8) }); d.category.text=labels[i]; d.power.text=titles[i]
                if(i==2){ d.power.visibility=View.GONE; d.value.minHeight=dp(48); d.value.gravity=android.view.Gravity.CENTER_VERTICAL } else { val k=listOf(0,2,0,5)[i]; d.power.setOnClickListener { change(k,if(d.power.isChecked) 1 else 0) } }
                when(i){ 0->{ slider=SeekBar(this); d.controls.addView(slider,-1,dp(48)); slider.max=100; slider.contentDescription="主灯亮度"; slider.progressTintList=ColorStateList.valueOf(getColor(R.color.pine)); slider.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener { override fun onProgressChanged(bar:SeekBar,p:Int,user:Boolean){ if(user) change(1,p) }; override fun onStartTrackingTouch(bar:SeekBar){}; override fun onStopTrackingTouch(bar:SeekBar){} }) }
                    1->{ button(d.controls,"−","降低目标温度"){change(3,(s[3]-1).coerceAtLeast(16))}; button(d.controls,"+","提高目标温度"){change(3,(s[3]+1).coerceAtMost(30))} }
                    2->listOf("开","合","停").forEachIndexed { j,t -> button(d.controls,t,"窗帘$t"){change(4,j)} }
                    3->listOf("低","中","高").forEachIndexed { j,t -> button(d.controls,t,"净化器${t}档"){change(6,j+1)} }
                }
            }
        }
        b.allOff.setOnClickListener { s[0]=0; s[2]=0; s[4]=2; s[5]=0; scene=-1; render() }; render()
    }
    private fun render(){ val count=s[0]+s[2]+s[5]+(if(s[4]!=2) 1 else 0); b.running.text="$count 台运行中"; b.allOff.isEnabled=count>0; b.metrics.text="湿度 52%　·　PM2.5 优　·　${cards.size} 台在线"
        names.indices.forEach { b.scenes.getChildAt(it).isSelected=it==scene }; slider.progress=s[1]
        val on=listOf(s[0]==1,s[2]==1,true,s[5]==1); val values=listOf("亮度 ${s[1]}%","目标 ${s[3]}°C","电动窗帘 · ${listOf("开启","闭合","暂停")[s[4]]}","${listOf("低","中","高")[s[6]-1]}档")
        cards.forEachIndexed { i,d -> d.power.isChecked=on[i]; d.value.text=values[i]; d.value.alpha=if(on[i]) 1f else .5f
            for(j in 0 until d.controls.childCount){ val v=d.controls.getChildAt(j); v.isEnabled=on[i] && !(i==1 && ((j==0 && s[3]==16)||(j==1 && s[3]==30))); v.alpha=if(v.isEnabled) 1f else .45f
                if(v is Button){ v.isSelected=(i==2 && j==s[4])||(i==3 && j+1==s[6]); v.backgroundTintList=ColorStateList.valueOf(getColor(if(v.isSelected) R.color.mint else R.color.room_bg)) }
            }
        }
    }
    override fun onSaveInstanceState(outState:Bundle){ super.onSaveInstanceState(outState); outState.putIntArray("devices",s.clone()); outState.putInt("scene",scene) }
}
```